// utils.js - Fonctions utilitaires communes

// Initialiser la sidebar
function initSidebar() {
    const sidebarToggle = document.getElementById('sidebarToggle');
    const sidebarClose = document.getElementById('sidebarClose');
    const sidebar = document.getElementById('sidebar');
    const mainContent = document.getElementById('mainContent');
    
    if (sidebarToggle) {
        sidebarToggle.addEventListener('click', function() {
            sidebar.classList.toggle('show');
        });
    }
    
    if (sidebarClose) {
        sidebarClose.addEventListener('click', function() {
            sidebar.classList.remove('show');
        });
    }
    
    // Fermer la sidebar en cliquant à l'extérieur sur mobile
    document.addEventListener('click', function(event) {
        if (window.innerWidth < 992) {
            if (sidebar && !sidebar.contains(event.target) && sidebarToggle && !sidebarToggle.contains(event.target)) {
                sidebar.classList.remove('show');
            }
        }
    });
}

// Vérifier l'authentification
function checkAuth() {
    const currentUser = JSON.parse(localStorage.getItem('currentUser'));
    return currentUser !== null;
}

// Afficher une notification toast
function showToast(message, type = 'info') {
    const toastEl = document.getElementById('authToast');
    const toastMessage = document.getElementById('toastMessage');
    
    if (!toastEl || !toastMessage) {
        // Créer un toast si il n'existe pas
        const toastContainer = document.createElement('div');
        toastContainer.className = 'toast-container position-fixed bottom-0 end-0 p-3';
        toastContainer.innerHTML = `
            <div id="dynamicToast" class="toast" role="alert" aria-live="assertive" aria-atomic="true">
                <div class="toast-header">
                    <i class="fas fa-bell text-primary me-2"></i>
                    <strong class="me-auto">ProTask</strong>
                    <button type="button" class="btn-close" data-bs-dismiss="toast"></button>
                </div>
                <div class="toast-body">${message}</div>
            </div>
        `;
        document.body.appendChild(toastContainer);
        
        const toast = new bootstrap.Toast(document.getElementById('dynamicToast'));
        toast.show();
        
        // Supprimer le toast après 5 secondes
        setTimeout(() => {
            if (toastContainer.parentNode) {
                toastContainer.parentNode.removeChild(toastContainer);
            }
        }, 5000);
        return;
    }
    
    // Mettre à jour le contenu et le style
    toastMessage.textContent = message;
    
    // Mettre à jour l'icône en fonction du type
    const toastIcon = toastEl.querySelector('.toast-header i');
    if (toastIcon) {
        switch(type) {
            case 'success':
                toastIcon.className = 'fas fa-check-circle text-success me-2';
                break;
            case 'error':
                toastIcon.className = 'fas fa-exclamation-circle text-danger me-2';
                break;
            case 'warning':
                toastIcon.className = 'fas fa-exclamation-triangle text-warning me-2';
                break;
            default:
                toastIcon.className = 'fas fa-info-circle text-primary me-2';
        }
    }
    
    // Afficher le toast
    const toast = new bootstrap.Toast(toastEl);
    toast.show();
}

// Formater une date
function formatDate(dateString) {
    if (!dateString) return 'Non définie';
    const date = new Date(dateString);
    return date.toLocaleDateString('fr-FR', {
        year: 'numeric',
        month: 'short',
        day: 'numeric'
    });
}

// Formater une date avec heure
function formatDateTime(dateString) {
    if (!dateString) return 'Non définie';
    const date = new Date(dateString);
    return date.toLocaleDateString('fr-FR', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

// Calculer le nombre de jours restants
function calculateDaysLeft(deadline) {
    if (!deadline) return null;
    const today = new Date();
    const deadlineDate = new Date(deadline);
    const diffTime = deadlineDate - today;
    return Math.ceil(diffTime / (1000 * 60 * 60 * 24));
}

// Calculer la progression d'un projet
function calculateProjectProgress(project) {
    if (!project.tasks || project.tasks.length === 0) return 0;
    
    const completedTasks = project.tasks.filter(task => task.status === 'done').length;
    return Math.round((completedTasks / project.tasks.length) * 100);
}

// Obtenir la couleur de progression
function getProgressColor(percentage) {
    if (percentage >= 80) return '#10b981';
    if (percentage >= 50) return '#f59e0b';
    return '#ef4444';
}

// Obtenir la classe de statut
function getStatusClass(status) {
    const statusMap = {
        'todo': 'bg-secondary',
        'inprogress': 'bg-primary',
        'done': 'bg-success',
        'late': 'bg-danger'
    };
    
    return statusMap[status] || 'bg-secondary';
}

// Obtenir le texte de statut
function getStatusText(status) {
    const statusMap = {
        'todo': 'À faire',
        'inprogress': 'En cours',
        'done': 'Terminé'
    };
    
    return statusMap[status] || 'À faire';
}

// Obtenir la classe de priorité
function getPriorityClass(priority) {
    const priorityMap = {
        'low': 'bg-success',
        'medium': 'bg-warning',
        'high': 'bg-danger',
        'critical': 'bg-purple'
    };
    
    return priorityMap[priority] || 'bg-secondary';
}

// Obtenir le texte de priorité
function getPriorityText(priority) {
    const priorityMap = {
        'low': 'Basse',
        'medium': 'Moyenne',
        'high': 'Haute',
        'critical': 'Critique'
    };
    
    return priorityMap[priority] || 'Moyenne';
}

// Générer une couleur aléatoire
function getRandomColor() {
    const colors = [
        '#6366f1', '#8b5cf6', '#ec4899', '#10b981', 
        '#f59e0b', '#ef4444', '#3b82f6', '#84cc16'
    ];
    return colors[Math.floor(Math.random() * colors.length)];
}

// Générer des projets d'exemple
function generateSampleProjects() {
    return [
        {
            id: 1,
            title: "Site e-commerce",
            description: "Développement d'un site e-commerce complet avec paiement en ligne et gestion des stocks",
            color: "#6366f1",
            startDate: "2023-06-01",
            deadline: "2023-09-15",
            manager: "Jean Dupont",
            status: "inprogress",
            members: [
                { id: 1, name: "Marie Martin" },
                { id: 2, name: "Pierre Durand" },
                { id: 4, name: "Thomas Petit" }
            ],
            tasks: [
                { id: 1, name: "Design UI/UX", description: "Créer les maquettes du site", duration: 10, priority: "high", status: "done", assignee: "Pierre Durand", competence: "design", progress: 100 },
                { id: 2, name: "Développement frontend", description: "Intégration HTML/CSS/JS", duration: 20, priority: "high", status: "inprogress", assignee: "Marie Martin", competence: "dev", progress: 75 },
                { id: 3, name: "Backend API", description: "Développement de l'API REST", duration: 25, priority: "high", status: "inprogress", assignee: "Thomas Petit", competence: "dev", progress: 60 },
                { id: 4, name: "Tests et déploiement", description: "Tests fonctionnels et déploiement", duration: 15, priority: "medium", status: "todo", assignee: null, competence: "dev", progress: 0 }
            ]
        },
        {
            id: 2,
            title: "Application mobile",
            description: "Application de gestion de finances personnelles pour iOS et Android",
            color: "#10b981",
            startDate: "2023-07-10",
            deadline: "2023-11-30",
            manager: "Marie Martin",
            status: "inprogress",
            members: [
                { id: 1, name: "Marie Martin" },
                { id: 3, name: "Sophie Bernard" }
            ],
            tasks: [
                { id: 5, name: "Analyse des besoins", description: "Réunions avec le client", duration: 7, priority: "medium", status: "done", assignee: "Marie Martin", competence: "gestion", progress: 100 },
                { id: 6, name: "Maquettes d'écrans", description: "Design des interfaces", duration: 12, priority: "high", status: "inprogress", assignee: "Sophie Bernard", competence: "design", progress: 40 },
                { id: 7, name: "Développement iOS", description: "Version iOS native", duration: 30, priority: "high", status: "todo", assignee: null, competence: "dev", progress: 0 }
            ]
        },
        {
            id: 3,
            title: "Campagne marketing",
            description: "Lancement d'une nouvelle campagne publicitaire pour le produit X",
            color: "#f59e0b",
            startDate: "2023-08-01",
            deadline: "2023-10-31",
            manager: "Sophie Bernard",
            status: "inprogress",
            members: [
                { id: 3, name: "Sophie Bernard" },
                { id: 2, name: "Pierre Durand" }
            ],
            tasks: [
                { id: 8, name: "Plan stratégique", description: "Élaboration de la stratégie", duration: 5, priority: "high", status: "done", assignee: "Sophie Bernard", competence: "marketing", progress: 100 },
                { id: 9, name: "Création des visuels", description: "Design des supports", duration: 10, priority: "medium", status: "inprogress", assignee: "Pierre Durand", competence: "design", progress: 30 }
            ]
        },
        {
            id: 4,
            title: "Refonte système",
            description: "Migration du système vers une nouvelle architecture cloud",
            color: "#8b5cf6",
            startDate: "2023-09-01",
            deadline: "2024-01-31",
            manager: "Jean Dupont",
            status: "todo",
            members: [
                { id: 1, name: "Jean Dupont" },
                { id: 4, name: "Thomas Petit" }
            ],
            tasks: [
                { id: 10, name: "Analyse de l'existant", description: "Audit du système actuel", duration: 15, priority: "medium", status: "inprogress", assignee: "Jean Dupont", competence: "gestion", progress: 20 }
            ]
        }
    ];
}

// Générer des membres d'exemple
function generateSampleMembers() {
    return [
        {
            id: 1,
            firstName: 'Marie',
            lastName: 'Martin',
            email: 'marie.martin@protask.com',
            role: 'membre',
            availability: 75,
            skills: ['dev', 'test'],
            currentWorkload: 60,
            projects: ['Site e-commerce', 'Application mobile'],
            phone: '+33 6 12 34 56 78',
            notes: 'Spécialisée en développement frontend et tests unitaires',
            createdAt: '2023-01-15'
        },
        {
            id: 2,
            firstName: 'Pierre',
            lastName: 'Durand',
            email: 'pierre.durand@protask.com',
            role: 'membre',
            availability: 50,
            skills: ['design', 'marketing'],
            currentWorkload: 80,
            projects: ['Site e-commerce', 'Campagne marketing'],
            phone: '+33 6 23 45 67 89',
            notes: 'Designer UI/UX avec expérience en marketing digital',
            createdAt: '2023-02-20'
        },
        {
            id: 3,
            firstName: 'Sophie',
            lastName: 'Bernard',
            email: 'sophie.bernard@protask.com',
            role: 'chef',
            availability: 100,
            skills: ['gestion', 'marketing'],
            currentWorkload: 40,
            projects: ['Campagne marketing', 'Refonte système'],
            phone: '+33 6 34 56 78 90',
            notes: 'Chef de projet expérimentée, PMP certifiée',
            createdAt: '2023-03-10'
        },
        {
            id: 4,
            firstName: 'Thomas',
            lastName: 'Petit',
            email: 'thomas.petit@protask.com',
            role: 'membre',
            availability: 100,
            skills: ['dev', 'support'],
            currentWorkload: 30,
            projects: ['Site e-commerce'],
            phone: '+33 6 45 67 89 01',
            notes: 'Développeur full-stack avec expertise en support technique',
            createdAt: '2023-04-05'
        }
    ];
}

// Obtenir tous les projets
function getProjects() {
    let projects = JSON.parse(localStorage.getItem('projects'));
    
    if (!projects || projects.length === 0) {
        projects = generateSampleProjects();
        localStorage.setItem('projects', JSON.stringify(projects));
    }
    
    return projects;
}

// Obtenir un projet par ID
function getProjectById(id) {
    const projects = getProjects();
    return projects.find(p => p.id === id);
}

// Obtenir tous les membres
function getMembers() {
    let members = JSON.parse(localStorage.getItem('members'));
    
    if (!members || members.length === 0) {
        members = generateSampleMembers();
        localStorage.setItem('members', JSON.stringify(members));
    }
    
    return members;
}

// Obtenir un membre par ID
function getMemberById(id) {
    const members = getMembers();
    return members.find(m => m.id === id);
}

// Obtenir toutes les tâches
function getAllTasks(projects) {
    const tasks = [];
    projects.forEach(project => {
        project.tasks.forEach(task => {
            tasks.push({
                ...task,
                projectId: project.id,
                projectTitle: project.title,
                projectColor: project.color
            });
        });
    });
    return tasks;
}

// Sauvegarder un projet
function saveProject(project) {
    const projects = getProjects();
    projects.push(project);
    localStorage.setItem('projects', JSON.stringify(projects));
}

// Sauvegarder un membre
function saveMember(member) {
    const members = getMembers();
    members.push(member);
    localStorage.setItem('members', JSON.stringify(members));
}

// Mettre à jour un projet
function updateProject(updatedProject) {
    const projects = getProjects();
    const index = projects.findIndex(p => p.id === updatedProject.id);
    
    if (index !== -1) {
        projects[index] = updatedProject;
        localStorage.setItem('projects', JSON.stringify(projects));
    }
}

// Mettre à jour un membre
function updateMember(updatedMember) {
    const members = getMembers();
    const index = members.findIndex(m => m.id === updatedMember.id);
    
    if (index !== -1) {
        members[index] = updatedMember;
        localStorage.setItem('members', JSON.stringify(members));
    }
}

// Supprimer un projet
function deleteProject(id) {
    const projects = getProjects();
    const updatedProjects = projects.filter(p => p.id !== id);
    localStorage.setItem('projects', JSON.stringify(updatedProjects));
}

// Supprimer un membre
function deleteMember(id) {
    const members = getMembers();
    const updatedMembers = members.filter(m => m.id !== id);
    localStorage.setItem('members', JSON.stringify(updatedMembers));
}

// Vérifier si l'utilisateur est un chef de projet
function isProjectManager() {
    const currentUser = JSON.parse(localStorage.getItem('currentUser'));
    return currentUser && currentUser.role === 'chef';
}

// Déconnexion
function logout() {
    localStorage.removeItem('currentUser');
    window.location.href = 'index.html';
}

// Export des fonctions utilitaires
window.checkAuth = checkAuth;
window.showToast = showToast;
window.formatDate = formatDate;
window.formatDateTime = formatDateTime;
window.calculateDaysLeft = calculateDaysLeft;
window.calculateProjectProgress = calculateProjectProgress;
window.getProgressColor = getProgressColor;
window.getStatusClass = getStatusClass;
window.getStatusText = getStatusText;
window.getPriorityClass = getPriorityClass;
window.getPriorityText = getPriorityText;
window.getProjects = getProjects;
window.getProjectById = getProjectById;
window.getMembers = getMembers;
window.getMemberById = getMemberById;
window.getAllTasks = getAllTasks;
window.logout = logout;