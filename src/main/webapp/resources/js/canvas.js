export class Plane {
    #canvas
    #ctx
    #offscreenCanvas
    #offscreenCtx
    #dots = []

    #canvasWidth
    #canvasHeight
    #centerX
    #centerY
    #scaleX
    #scaleY
    #padding
    #colors
    #tickCount
    #maxValue
    #labelFont
    #tickLengthX
    #tickLengthY
    #dotRadius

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
            ...options.colors,
        };
        this.#tickCount = options.tickCount ?? 11;
        this.#maxValue = options.maxValue ?? 5; // От -5 до 5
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

        ctx.beginPath();
        ctx.moveTo(x, y);
        ctx.arc(x, y, r * scaleX, Math.PI, Math.PI * 1.5, false);
        ctx.closePath();
        ctx.fill();

        ctx.beginPath();
        ctx.moveTo(x - r * scaleX, y);
        ctx.lineTo(x - (r / 2) * scaleX, y);
        ctx.lineTo(x - (r / 2) * scaleX, y - (r / 2) * scaleY);
        ctx.closePath();
        ctx.fill();

        ctx.beginPath();
        ctx.moveTo(x, y + (r / 2) * scaleY);
        ctx.lineTo(x + (r / 2) * scaleX, y + (r / 2) * scaleY);
        ctx.lineTo(x + (r / 2) * scaleX, y + r * scaleY);
        ctx.lineTo(x, y + r * scaleY);
        ctx.closePath();
        ctx.fill();
    }

    #drawDot(dot, ctx) {
        ctx.beginPath();
        const scaleX = this.#scaleX;
        const scaleY = this.#scaleY;
        ctx.arc(this.#centerX + dot.x * scaleX,
            this.#centerY - dot.y * scaleY,
            this.#dotRadius, 0, Math.PI * 2, false);
        ctx.fillStyle = dot.hit ? this.#colors.successDot : this.#colors.wrongDot;
        ctx.fill();
        ctx.closePath();
    }

    #drawDots(ctx) {
        this.#dots.forEach((dot) => this.#drawDot(dot, ctx));
    }

    fullRender(r) {
        this.#clearPlane(this.#offscreenCtx);
        this.#drawAxes(this.#offscreenCtx);
        this.#drawTicks(this.#offscreenCtx);
        this.render(r);
    }

    render(r) {
        this.#ctx.drawImage(this.#offscreenCanvas, 0, 0);
        this.#drawFunc(this.#ctx, r);
        this.#drawDots(this.#ctx);
    }

    setDots(dots) {
        this.#dots = dots;
        this.render(this.#currentR);
    }

    _currentR = 1;
    setR(r) { this._currentR = r; }
    get currentR() { return this._currentR; }
}