// Só mostra o relógio andando; quem conta e soma as horas é o servidor (ItemColecao.encerrarSessao).
// Todo elemento com data-inicio (milissegundos desde 1970) mostra o tempo passado desde esse instante.

function formatarTempo(milissegundos) {
    const totalSegundos = Math.max(0, Math.floor(milissegundos / 1000));
    const horas = Math.floor(totalSegundos / 3600);
    const minutos = Math.floor((totalSegundos % 3600) / 60);
    const segundos = totalSegundos % 60;
    return [horas, minutos, segundos].map(n => String(n).padStart(2, "0")).join(":");
}

function atualizarRelogios() {
    document.querySelectorAll("[data-inicio]").forEach(relogio => {
        relogio.textContent = formatarTempo(Date.now() - Number(relogio.dataset.inicio));
    });
}

atualizarRelogios();
setInterval(atualizarRelogios, 1000);
