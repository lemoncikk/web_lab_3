export class Plane {
    #canvas;
    #ctx;
    #offscreenCanvas;
    #offscreenCtx;
    #dots = [];
    #currentR = 1;

    #canvasWidth;
    #canvasHeight;
    #centerX;
    #centerY;
    #scaleX;
    #scaleY;
    #padding;
    #colors;
    #tickCount;
    #maxValue;
    #labelFont;
    #tickLengthX;
    #tickLengthY;
    #dotRadius;

    constructor(canvas, options = {}) {
        this.#canvas = canvas;
        this.#ctx = canvas.getContext("2d");

        const rect = canvas.getBoundingClientRect();
        this.#canvasWidth = rect.width;
        this.#canvasHeight = rect.height;

        this.#offscreenCanvas = document.createElement("canvas");
        this.#offscreenCtx = this.#offscreenCanvas.getContext("2d");
        this.#offscreenCanvas.width = this.#canvasWidth;
        this.#offscreenCanvas.height = this.#canvasHeight;

        this.#centerX = this.#canvasWidth / 2;
        this.#centerY = this.#canvasHeight / 2;

        this.#padding = options.padding ?? 20;
        this.#colors = {
            clearColor: "#fff",
            coordsLine: "#222",
            label: "#333",
            funcPlace: "rgba(51,152,253,0.7)",
            wrongDot: "#ff0000",
            successDot: "#13d616",
        };
        this.#tickCount = options.tickCount ?? 11;
        this.#maxValue = options.maxValue ?? 5;
        this.#labelFont = options.labelFont ?? "14px Arial";
        this.#tickLengthX = options.tickLengthX ?? 12;
        this.#tickLengthY = options.tickLengthY ?? 12;
        this.#dotRadius = options.dotRadius ?? 5;

        this.#scaleX = (this.#canvasWidth - 2 * this.#padding) / (this.#maxValue * 2);
        this.#scaleY = (this.#canvasHeight - 2 * this.#padding) / (this.#maxValue * 2);
    }

    #clearPlane(ctx) {
        ctx.fillStyle = this.#colors.clearColor;
        ctx.fillRect(0, 0, this.#canvasWidth, this.#canvasHeight);
    }

    #drawAxes(ctx) {
        const w = this.#canvasWidth;
        const h = this.#canvasHeight;
        const p = this.#padding;

        ctx.strokeStyle = this.#colors.coordsLine;
        ctx.beginPath();
        ctx.moveTo(this.#centerX, p);
        ctx.lineTo(this.#centerX, h - p);
        ctx.moveTo(p, this.#centerY);
        ctx.lineTo(w - p, this.#centerY);
        ctx.stroke();
    }

    #drawTicks(ctx) {
        const w = this.#canvasWidth;
        const h = this.#canvasHeight;
        const p = this.#padding;
        const n = this.#tickCount;
        const maxValue = this.#maxValue;

        const stepX = (w - 2 * p) / (n - 1);
        const stepY = (h - 2 * p) / (n - 1);

        const tickW = this.#tickLengthX / 2;
        const tickH = this.#tickLengthY / 2;

        ctx.font = this.#labelFont;
        ctx.fillStyle = this.#colors.label;

        for (let i = 0; i < n; i++) {
            const cx = p + stepX * i;
            const cy = p + stepY * i;
            const valueW = -maxValue + (2 * maxValue / (n - 1)) * i;
            const valueH = maxValue - (2 * maxValue / (n - 1)) * i;

            if (Math.abs(valueW) < 1e-6) continue;

            ctx.beginPath();
            ctx.moveTo(cx, h / 2 - tickH);
            ctx.lineTo(cx, h / 2 + tickH);
            ctx.moveTo(w / 2 - tickW, cy);
            ctx.lineTo(w / 2 + tickW, cy);
            ctx.stroke();

            if (Math.abs(i - (n-1)/2) > 1) {
                ctx.textAlign = "center";
                ctx.textBaseline = "top";
                ctx.fillText(valueW.toFixed(1), cx, h / 2 + tickH + 4);
                ctx.textAlign = "right";
                ctx.textBaseline = "middle";
                ctx.fillText(valueH.toFixed(1), w / 2 - tickW - 6, cy);
            }
        }
    }

    #drawFunc(ctx, r) {
        const scaleX = this.#scaleX;
        const scaleY = this.#scaleY;
        const x = this.#centerX;
        const y = this.#centerY;

        ctx.fillStyle = this.#colors.funcPlace;

        // 1) Треугольник: (-R, 0), (0, 0), (0, R)
        ctx.beginPath();
        ctx.moveTo(x - r * scaleX, y);       // (-R, 0)
        ctx.lineTo(x, y);                    // (0, 0)
        ctx.lineTo(x, y - r * scaleY);       // (0, R)
        ctx.closePath();
        ctx.fill();

        // 2) Четверть круга (радиус R/2): (0, 0) до (R/2, 0), (0, R/2)
        ctx.beginPath();
        ctx.moveTo(x, y);                    // (0,0)
        // Math.PI * 1.5 это верх, Math.PI * 2 это право
        ctx.arc(x, y, (r / 2) * scaleX, Math.PI * 1.5, Math.PI * 2, false);
        ctx.lineTo(x, y);                    // закрываем обратно в (0,0)
        ctx.fill();

        // 3) Квадрат: (0, 0), (R, 0), (R, -R), (0, -R)
        ctx.beginPath();
        ctx.moveTo(x, y);                    // (0, 0)
        ctx.lineTo(x + r * scaleX, y);       // (R, 0)
        ctx.lineTo(x + r * scaleX, y + r * scaleY); // (R, -R)
        ctx.lineTo(x, y + r * scaleY);       // (0, -R)
        ctx.closePath();
        ctx.fill();
    }

    #drawDot(dot, ctx) {
        ctx.beginPath();
        ctx.arc(this.#centerX + dot.x * this.#scaleX, this.#centerY - dot.y * this.#scaleY,
            this.#dotRadius, 0, Math.PI * 2, false);
        ctx.fillStyle = dot.hit ? this.#colors.successDot : this.#colors.wrongDot;
        ctx.fill();
        ctx.closePath();
    }

    fullRender(r) {
        this.#currentR = r;
        this.#clearPlane(this.#offscreenCtx);
        this.#drawAxes(this.#offscreenCtx);
        this.#drawTicks(this.#offscreenCtx);
        this.render(r);
    }

    render(r) {
        this.#ctx.drawImage(this.#offscreenCanvas, 0, 0);
        this.#drawFunc(this.#ctx, r);
        this.#dots.forEach(dot => this.#drawDot(dot, this.#ctx));
    }

    setDots(dots) {
        this.#dots = dots;
        this.render(this.#currentR);
    }

    addDot(dot) {
        this.#dots.push(dot);
        this.render(this.#currentR);
    }
}