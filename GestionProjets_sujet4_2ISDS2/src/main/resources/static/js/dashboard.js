
// Gestion de la barre latérale
document.addEventListener('DOMContentLoaded', function() {
    const sidebarToggle = document.getElementById('sidebarToggle');
    const sidebar = document.getElementById('sidebar');
    const mainContent = document.getElementById('mainContent');


    if (sidebarToggle && sidebar) {
        sidebarToggle.addEventListener('click', function() {
            sidebar.classList.toggle('collapsed');
            if (mainContent) {
                mainContent.classList.toggle('sidebar-collapsed');
            }
        });
    }
  
});


document.addEventListener('DOMContentLoaded', function() {
    // Vérifier si les données sont disponibles
    if (!window.dashboardData) {
        console.warn('Aucune donnée de tableau de bord disponible');
        return;
    }

    const { distributionTaches, statistiquesCharge, statistiquesAvancementProjets } = window.dashboardData;
    
    // Configuration globale
    Chart.defaults.font.family = "'Segoe UI', Tahoma, Geneva, Verdana, sans-serif";
    Chart.defaults.color = '#666';

	
	
    // 1. Distribution des Tâches 
    const ctxTaches = document.getElementById('tachesChart');
    if (ctxTaches) {
        new Chart(ctxTaches.getContext('2d'), {
            type: 'doughnut',
            data: {
                labels: ['À faire', 'En cours', 'Terminé'],
                datasets: [{
                    data: [
                        distributionTaches.A_FAIRE || 0,
                        distributionTaches.EN_COURS || 0,
                        distributionTaches.TERMINEE || 0
                    ],
                    backgroundColor: ['#6c7a89', '#3498db', '#2ecc71'],
                    borderWidth: 3,
                    borderColor: '#fff'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        position: 'left',
                        align: 'center',
                        labels: {
                            padding: 20,
                            font: { size: 14 },
                            generateLabels: function(chart) {
                                const data = chart.data;
                                return data.labels.map((label, i) => ({
                                    text: label + '\n' + data.datasets[0].data[i],
                                    fillStyle: data.datasets[0].backgroundColor[i],
                                    hidden: false,
                                    index: i
                                }));
                            }
                        }
                    },
                    tooltip: {
                        enabled: true
                    }
                },
                layout: {
                    padding: 20
                }
            }
        });
    }

	
	
    // 2. Charge par membre 
    const ctxCharge = document.getElementById('chargeChart');
    if (ctxCharge && statistiquesCharge.length > 0) {
        const membresNoms = statistiquesCharge.map(s => s.nom.split(' ')[0]);
        const chargeActuelle = statistiquesCharge.map(s => s.chargeActuelle);
        const disponibilite = statistiquesCharge.map(s => s.disponibilite);

        new Chart(ctxCharge.getContext('2d'), {
            type: 'bar',
            data: {
                labels: membresNoms,
                datasets: [{
                    label: 'Charge Actuelle (h)',
                    data: chargeActuelle,
                    backgroundColor: '#3498db',
                    borderRadius: 5
                }, {
                    label: 'Disponibilité (h)',
                    data: disponibilite,
                    backgroundColor: '#e74c3c',
                    borderRadius: 5
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        position: 'bottom',
                        labels: { padding: 10 }
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        grid: { color: '#f0f0f0' }
                    },
                    x: {
                        grid: { display: false }
                    }
                }
            }
        });
    }

	
    // 3. Avancement des projets 
    const ctxProjets = document.getElementById('projetsChart');
    if (ctxProjets) {

        if (statistiquesAvancementProjets && statistiquesAvancementProjets.length > 0) {
            const projetsTitres = statistiquesAvancementProjets.map(p => 
                p.titre.length > 30 ? p.titre.substring(0, 30) + '...' : p.titre
            );
            const projetsAvancement = statistiquesAvancementProjets.map(p => p.pourcentageAvancement);
            const projetsColors = projetsAvancement.map(p => {
                if (p >= 80) return '#2ecc71';
                if (p >= 50) return '#f39c12';
                return '#e74c3c';
            });

            new Chart(ctxProjets.getContext('2d'), {
                type: 'bar',
                data: {
                    labels: projetsTitres,
                    datasets: [{
                        label: 'Avancement (%)',
                        data: projetsAvancement,
                        backgroundColor: projetsColors,
                        borderRadius: 5
                    }]
                },
                options: {
                    indexAxis: 'y',
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { display: false }
                    },
                    scales: {
                        x: {
                            beginAtZero: true,
                            max: 100,
                            grid: { color: '#f0f0f0' }
                        },
                        y: {
                            grid: { display: false }
                        }
                    }
                }
            });
        } else {
            // si pas de données
            const canvas = ctxProjets;
            const ctx = canvas.getContext('2d');
            ctx.font = '16px Arial';
            ctx.fillStyle = '#999';
            ctx.textAlign = 'center';
            ctx.fillText('Aucun projet disponible', canvas.width / 2, canvas.height / 2);
        }
    }
});



// Export du rapport d'avancement
document.addEventListener("DOMContentLoaded", () => {
    const exportBtn = document.getElementById("exportBtn");
    if (!exportBtn) return;

    exportBtn.addEventListener("click", () => {
        const { jsPDF } = window.jspdf;
        const pdf = new jsPDF("p", "mm", "a4");  //orientation de la page: portrait (p)
        const pageWidth = pdf.internal.pageSize.getWidth();
        const pageHeight = pdf.internal.pageSize.getHeight();
        let page = 1;

        const margins = { left: 20, right: 20, top: 20, bottom: 25 };
        const sectionSpacing = 12;
        const rowHeight = 10;

        const footer = (pageNum) => {
            pdf.setFontSize(9);
            pdf.setTextColor(120);
            pdf.text(`Rapport d'avancement ProTask — Page ${pageNum}`, pageWidth / 2, pageHeight - 10, { align: "center" });
            pdf.setTextColor(0);
        };

        const addSectionTitle = (title, yPos) => {
            pdf.setFillColor(60, 72, 200);
            pdf.rect(margins.left, yPos, pageWidth - margins.left - margins.right, 8, "F");
            pdf.setTextColor(255);
            pdf.setFontSize(13);
            pdf.setFont(undefined, "bold");
            pdf.text(title, margins.left + 3, yPos + 5.5);
            pdf.setTextColor(0);
            pdf.setFont(undefined, "normal");
            return yPos + 8;
        };

        // ---------------- PAGE DE GARDE ----------------
        pdf.setFillColor(60, 72, 200);
        pdf.rect(0, 0, pageWidth, 100, "F");
        pdf.setTextColor(255);
        pdf.setFontSize(28);
        pdf.text("ProTask", pageWidth / 2, 50, { align: "center" });
        pdf.setFontSize(18);
        pdf.text("Rapport d'avancement des projets", pageWidth / 2, 70, { align: "center" });
        pdf.setTextColor(0);
        pdf.setFontSize(12);
        let y = 120;
        pdf.text(`Date : ${new Date().toLocaleDateString()}`, 30, y);
        y += 10;
        pdf.text("Type de rapport : Avancement global", 30, y);
        footer(page);

        // ---------------- PAGE 2 ----------------
        pdf.addPage();
        page++;
        y = margins.top;

        // Titre 
        pdf.setFontSize(20);
        pdf.setFont(undefined, "bold");
        pdf.setTextColor(60, 72, 200);
        pdf.text("Tableau de bord", margins.left, y);
        pdf.setTextColor(0);
        pdf.setFont(undefined, "normal");
        y += 15;

        // ---------------- 1. INDICATEURS CLÉS ----------------
        y = addSectionTitle("1. Indicateurs clés", y);
        y += 6;

        pdf.setFontSize(10);
        const stats = document.querySelectorAll(".stats-container .stat-card");
        const statsArray = [];
        stats.forEach(card => {
            const label = card.querySelector("h3")?.innerText || "";
            const value = card.querySelector(".value")?.innerText || "";
            statsArray.push({ label, value });
        });

        // Affichage en grille 2x2 
        const cardWidth = (pageWidth - margins.left - margins.right - 8) / 2;
        const cardHeight = 22;
        let xPos = margins.left;
        let cardCount = 0;

        const cardColors = [
            [60, 72, 200],   // Bleu
            [46, 204, 113],  // Vert
            [243, 156, 18],  // Orange
            [155, 89, 182]   // Violet
        ];

        statsArray.forEach((stat, index) => {
            if (cardCount === 2) {
                xPos = margins.left;
                y += cardHeight + 4;
                cardCount = 0;
            }

            const currentColor = cardColors[index % cardColors.length];

            // Ombre légère
            pdf.setFillColor(220, 220, 220);
            pdf.roundedRect(xPos + 0.5, y + 0.5, cardWidth, cardHeight, 2, 2, "F");

            // Fond de la carte
            pdf.setFillColor(255, 255, 255);
            pdf.roundedRect(xPos, y, cardWidth, cardHeight, 2, 2, "F");
            
            // Bordure
            pdf.setDrawColor(...currentColor);
            pdf.setLineWidth(0.5);
            pdf.roundedRect(xPos, y, cardWidth, cardHeight, 2, 2, "S");
            pdf.setLineWidth(0.2);

            // Barre colorée en haut
            pdf.setFillColor(...currentColor);
            pdf.rect(xPos + 2, y + 2, cardWidth - 4, 3, "F");

            // Label
            pdf.setFontSize(9);
            pdf.setTextColor(100, 100, 100);
            pdf.text(stat.label.toUpperCase(), xPos + 5, y + 11);

            // Valeur
            pdf.setFontSize(18);
            pdf.setFont(undefined, "bold");
            pdf.setTextColor(...currentColor);
            pdf.text(stat.value, xPos + 5, y + 19);
            pdf.setFont(undefined, "normal");
            pdf.setTextColor(0);

            xPos += cardWidth + 4;
            cardCount++;
        });

        y += cardHeight + sectionSpacing;

        // ---------------- 2. DISTRIBUTION DES TÂCHES ----------------
        y = addSectionTitle("2. Distribution des statuts des tâches", y);
        y += 8;

        
        const chartEl = document.getElementById("tachesChart");
        const chartWidth = 75;
        const chartHeight = 50;
        
        if (chartEl) {
            const chartInstance = Chart.getChart(chartEl);
            if (chartInstance) {
                const chartImg = chartInstance.toBase64Image();
                pdf.addImage(chartImg, "PNG", margins.left, y, chartWidth, chartHeight);
            }
        }


        const tableX = margins.left + chartWidth + 10;
        const colWidth1 = 45;
        const colWidth2 = 30;
        let tableY = y;

        const tachesData = [
            { label: "À faire", value: window.dashboardData.distributionTaches.A_FAIRE || 0, color: [52, 152, 219] },
            { label: "En cours", value: window.dashboardData.distributionTaches.EN_COURS || 0, color: [243, 156, 18] },
            { label: "Terminé", value: window.dashboardData.distributionTaches.TERMINEE || 0, color: [46, 204, 113] }
        ];

        pdf.setFontSize(10);

        tachesData.forEach((row, index) => {

            if (index % 2 === 0) {
                pdf.setFillColor(250, 250, 250);
                pdf.rect(tableX, tableY, colWidth1 + colWidth2, rowHeight, "F");
            }


            pdf.setFillColor(...row.color);
            pdf.circle(tableX + 3, tableY + rowHeight/2, 2, "F");


            pdf.setTextColor(0);
            pdf.text(row.label, tableX + 8, tableY + 6.5);


            pdf.setFont(undefined, "bold");
            pdf.text(String(row.value), tableX + colWidth1 + 5, tableY + 6.5);
            pdf.setFont(undefined, "normal");


            pdf.setDrawColor(220);
            pdf.line(tableX, tableY + rowHeight, tableX + colWidth1 + colWidth2, tableY + rowHeight);

            tableY += rowHeight;
        });

        y = Math.max(y + chartHeight, tableY) + sectionSpacing;

        // ---------------- 3. AVANCEMENT DES PROJETS ----------------
        y = addSectionTitle("3. Avancement des projets", y);
        y += 8;

        pdf.setFontSize(10);
        const projColWidth1 = 110;
        const projColWidth2 = 50;

        // En-tête du tableau
        pdf.setFillColor(235, 240, 245);
        pdf.rect(margins.left, y, projColWidth1, rowHeight, "F");
        pdf.rect(margins.left + projColWidth1, y, projColWidth2, rowHeight, "F");
        
        pdf.setFont(undefined, "bold");
        pdf.text("Nom du projet", margins.left + 3, y + 6.5);
        pdf.text("Progression", margins.left + projColWidth1 + 3, y + 6.5);
        pdf.setFont(undefined, "normal");
        y += rowHeight;

        window.dashboardData.statistiquesAvancementProjets.forEach((projet, index) => {

            if (index % 2 === 1) {
                pdf.setFillColor(250, 250, 250);
                pdf.rect(margins.left, y, projColWidth1 + projColWidth2, rowHeight, "F");
            }


            pdf.setTextColor(0);
            const projetName = projet.titre || "N/A";
            pdf.text(pdf.splitTextToSize(projetName, projColWidth1 - 6), margins.left + 3, y + 6.5);


            const pourcentage = projet.pourcentageAvancement != null 
                ? projet.pourcentageAvancement.toFixed(0)
                : 0;


            const barX = margins.left + projColWidth1 + 3;
            const barWidth = 35;
            const barHeight = 5;
            const barY = y + (rowHeight - barHeight) / 2;


            pdf.setFillColor(230);
            pdf.roundedRect(barX, barY, barWidth, barHeight, 1, 1, "F");

            // Barre de progression avec couleur
            const fillWidth = (barWidth * pourcentage) / 100;
            if (pourcentage >= 80) {
                pdf.setFillColor(46, 204, 113);
            } else if (pourcentage >= 50) {
                pdf.setFillColor(243, 156, 18);
            } else {
                pdf.setFillColor(231, 76, 60);
            }
            pdf.roundedRect(barX, barY, fillWidth, barHeight, 1, 1, "F");


            pdf.setFontSize(9);
            pdf.setFont(undefined, "bold");
            pdf.text(pourcentage + "%", barX + barWidth + 3, y + 6.5);
            pdf.setFont(undefined, "normal");
            pdf.setFontSize(10);


            pdf.setDrawColor(220);
            pdf.line(margins.left, y + rowHeight, margins.left + projColWidth1 + projColWidth2, y + rowHeight);

            y += rowHeight;
        });

        footer(page);
        pdf.save("Rapport_ProTask.pdf");
    });
});

