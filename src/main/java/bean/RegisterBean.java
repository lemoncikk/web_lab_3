package bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.transaction.TransactionalException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import service.UserService;

@Named("registerBean")
@RequestScoped
public class RegisterBean {

    @Inject
    private UserService users;

    @NotBlank(message = "Введите логин")
    @Pattern(regexp = "[A-Za-z0-9_]{3,32}",
            message = "Логин: 3–32 символа, латиница, цифры и _")
    private String username;

    @NotBlank(message = "Введите пароль")
    @Size(min = 8, max = 128, message = "Пароль: от 8 до 128 символов")
    private String password;

    private String confirm;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirm() { return confirm; }
    public void setConfirm(String confirm) { this.confirm = confirm; }

    public String register() {
        FacesContext context = FacesContext.getCurrentInstance();

        if (!password.equals(confirm)) {
            context.addMessage("registerForm:confirm",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Пароли не совпадают", null));
            return null;
        }

        try {
            users.register(username, password);
        } catch (UserService.UserAlreadyExistsException e) {
            context.addMessage("registerForm:username",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Такой логин уже занят", null));
            return null;
        } catch (TransactionalException e) {
            // например, гонка двух регистраций с одним логином: сработал уникальный индекс БД
            context.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Не удалось зарегистрироваться, попробуйте ещё раз", null));
            return null;
        }

        context.getExternalContext().getFlash().setKeepMessages(true);
        context.addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Регистрация прошла успешно, войдите", null));
        return "login?faces-redirect=true";
    }
}