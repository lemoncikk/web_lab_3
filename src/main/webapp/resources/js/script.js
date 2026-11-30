import { Plane } from "./canvas.js";

document.addEventListener("DOMContentLoaded", () => {
    const canvas = document.getElementById("plane");
    if (!canvas) return;

    const plane = new Plane(canvas, {
        padding: 20, tickCount: 11, maxValue: 5, dotRadius: 5
    });

    // Получаем текущий R из radio-кнопок JSF
    function getCurrentR() {
        // JSF генерирует id с префиксом формы, например "form:r"
        const radios = document.querySelectorAll('input[name="form:r"]');
        for (let r of radios) {
            if (r.checked) return parseFloat(r.value);
        }
        return 1; // по умолчанию
    }

    function updateCanvas() {
        const r = getCurrentR();
        plane.setR(r);
        plane.fullRender(r);
    }

    updateCanvas();

    document.querySelectorAll('input[name="form:r"]').forEach(radio => {
        radio.addEventListener('change', updateCanvas);
    });

    canvas.addEventListener("click", (event) => {
        const rect = canvas.getBoundingClientRect();
        const clickX = event.clientX - rect.left;
        const clickY = event.clientY - rect.top;

        const scale = (canvas.width - 40) / 10;
        const centerX = canvas.width / 2;
        const centerY = canvas.height / 2;

        let x = (clickX - centerX) / scale;
        let y = (centerY - clickY) / scale;

        x = Math.round(x);
        y = Math.round(y * 100) / 100;

        if (x < -5 || x > 3) return;
        if (y < -3 || y > 3) return;

        document.getElementById("form:canvasX").value = x;
        document.getElementById("form:canvasY").value = y;

        document.getElementById("form:canvasSubmit").click();
    });
});