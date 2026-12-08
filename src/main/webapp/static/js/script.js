import { Plane } from "./canvas.js";

const X_MIN = -5, X_MAX = 3;
const Y_MIN = -3, Y_MAX = 3;
const R_VALUES = [1, 2, 3, 4, 5];

const clamp = (v, lo, hi) => Math.min(hi, Math.max(lo, v));
const label = document.getElementById('areaLabel');
document.addEventListener("DOMContentLoaded", () => {
    const canvas = document.getElementById("plane");
    if (!canvas) return;

    const plane = new Plane(canvas, { padding: 20, tickCount: 11, maxValue: 5 });

    const errorBox = document.createElement("div");
    errorBox.className = "error";
    canvas.insertAdjacentElement("afterend", errorBox);
    const showError = (msg) => { errorBox.textContent = msg; };

    const radios = () => document.querySelectorAll('input[name="form:r"]');

    function getCurrentR() {
        for (const radio of radios()) {
            if (radio.checked) {
                const v = Number(radio.value);
                return R_VALUES.includes(v) ? v : null;
            }
        }
        return null;
    }

    function updateCanvas() {
        plane.fullRender(getCurrentR() ?? 0);
    }

    radios().forEach(radio => radio.addEventListener("change", updateCanvas));
    updateCanvas();

    window.refreshDots = () => {
        plane.setDots(window.SERVER_HISTORY || []);
        if (window.AREA) {
            plane.setArea(window.AREA);
            if (label) label.textContent = 'Фигура: версия №' + window.AREA.id;
        }
    };
    window.refreshDots();

    window.validateForm = () => {
        const input = document.getElementById("form:y:field");
        if (input) {
            const raw = input.value.trim();
            let msg = "";
            if (raw === "") {
                msg = "Введите Y";
            } else if (!/^-?\d+(\.\d+)?$/.test(raw)) {
                msg = "Y должен быть числом (разделитель — точка)";
            } else if (Number(raw) < Y_MIN || Number(raw) > Y_MAX) {
                msg = `Y должен быть от ${Y_MIN} до ${Y_MAX}`;
            }
            input.setCustomValidity(msg);
            if (msg) {
                input.reportValidity();
                return false;
            }
        }
        if (getCurrentR() === null) {
            showError("Выберите R");
            return false;
        }
        showError("");
        return true;
    };

    canvas.addEventListener("click", (event) => {
        const r = getCurrentR();
        if (r === null) {
            showError("Выберите R: запрос не отправлен");
            return;
        }
        showError("");

        const rect = canvas.getBoundingClientRect();
        const k = canvas.width / rect.width;
        const scale = (canvas.width - 40) / 10;
        const centerX = canvas.width / 2;
        const centerY = canvas.height / 2;

        const rawX = ((event.clientX - rect.left) * k - centerX) / scale;
        const rawY = (centerY - (event.clientY - rect.top) * k) / scale;

        const x = clamp(Math.round(rawX), X_MIN, X_MAX);
        const y = Math.round(clamp(rawY, Y_MIN, Y_MAX) * 100) / 100;

        window.sendPoint({ canvasX: x, canvasY: y, canvasR: r });
    });
});