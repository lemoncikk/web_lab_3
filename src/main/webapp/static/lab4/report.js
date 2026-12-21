const graph = document.getElementById('graph');
const table = document.getElementById('changed');

const rowOf = (index) => table.querySelector(`tr[data-index="${index}"]`);
const dotOf = (index) => graph.querySelector(`.dot[data-index="${index}"]`);

function select(index) {
    const row = rowOf(index);
    const wasActive = row?.classList.contains('active');

    document.querySelectorAll('.active').forEach((el) => el.classList.remove('active'));
    if (wasActive) {
        return;
    }

    row?.classList.add('active');
    const dot = dotOf(index);
    if (dot) {
        dot.classList.add('active');
        graph.append(dot);
    }
}

table.addEventListener('click', (e) => {
    const row = e.target.closest('tr[data-index]');
    if (row) {
        select(row.dataset.index);
    }
});

graph.addEventListener('click', (e) => {
    const dot = e.target.closest('.dot');
    if (!dot) {
        return;
    }
    select(dot.dataset.index);
    rowOf(dot.dataset.index)?.scrollIntoView({ block: 'nearest' });
});