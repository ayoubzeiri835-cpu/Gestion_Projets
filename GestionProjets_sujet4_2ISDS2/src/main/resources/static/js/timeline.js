document.addEventListener("DOMContentLoaded", () => {


    const items = document.querySelectorAll(".timeline-item");


    /* ======================
       CHANGER DE VUE (IDÉE 2)
    ====================== */
    function changerVue(type) {
        if (type === "projet") {
            items.forEach(i => i.style.display = "block");
        }


        if (type === "membre") {
            const membre = prompt("Nom du membre ?");
            items.forEach(i => {
                i.style.display =
                    i.dataset.membre === membre ? "block" : "none";
            });
        }


        if (type === "urgence") {
            items.forEach(i => {
                i.style.display =
                    i.dataset.etat === "RISQUE" ||
                    i.dataset.etat === "SURCHARGE"
                        ? "block" : "none";
            });
        }
    }


    // rendre la fonction globale (pour HTML)
    window.changerVue = changerVue;


    /* ======================
       SIMULATION TEMPS (IDÉE 3)
    ====================== */
    const slider = document.getElementById("timelineSlider");
    const label = document.getElementById("jourActuel");


    slider.addEventListener("input", () => {
        const day = parseInt(slider.value);
        label.textContent = day;


        items.forEach(i => {
            const priorite = parseInt(i.dataset.priorite);
            i.style.opacity = priorite <= day ? "1" : "0.3";
        });
    });


});


