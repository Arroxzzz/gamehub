// Botões − e + ao lado de um campo de número: cada clique anda um "step" do campo (ex.: meia hora).
// Só ajudam a preencher; quem valida as horas é o servidor (ItemColecao, FE01 do UC04).

function alterarNumero(botao) {
    const campo = botao.parentElement.querySelector("input[type=number]");
    if (botao.dataset.passo === "1") {
        campo.stepUp();
    } else {
        campo.stepDown(); // não passa do mínimo (min="0")
    }
}

document.querySelectorAll("[data-passo]").forEach(botao => {
    botao.addEventListener("click", () => alterarNumero(botao));
});
