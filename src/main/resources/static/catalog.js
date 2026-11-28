const hideDialog = document.querySelector("#hide-dialog");
if (hideDialog) {
    let selectedForm = null;
    document.querySelectorAll("[data-hide]").forEach(button => {
        button.addEventListener("click", () => {
            selectedForm = button.form;
            hideDialog.returnValue = "cancel";
            hideDialog.showModal();
        });
    });
    hideDialog.addEventListener("close", () => {
        if (hideDialog.returnValue === "hide" && selectedForm) {
            selectedForm.requestSubmit();
        }
        selectedForm = null;
    });
}

const modelSearch = document.querySelector("#model-query");
if (modelSearch) {
    const models = [...document.querySelectorAll("#model-list .model")];
    const count = document.querySelector("#model-count");
    const updateCount = () => {
        const selected = models.filter(model => model.querySelector("input").checked).length;
        count.textContent = "Выбрано: " + selected;
    };
    modelSearch.addEventListener("input", () => {
        const query = modelSearch.value.trim().toLowerCase();
        models.forEach(model => {
            model.hidden = !model.textContent.toLowerCase().includes(query);
        });
    });
    models.forEach(model => model.addEventListener("change", updateCount));
    updateCount();
}
