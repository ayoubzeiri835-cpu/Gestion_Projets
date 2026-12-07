// membres.js - Gestion des membres

document.addEventListener('DOMContentLoaded', function() {
    // Initialisation
    initSidebar();
    loadMembers();
    setupEventListeners();
    updateStats();
    
    // Vérifier l'authentification
    // if (!checkAuth()) {
    //     window.location.href = 'index.html';
    //     return;
    // }
});

// Charger les membres
function loadMembers(filter = 'all') {
    const members = getMembers();
    const membersGrid = document.getElementById('membersGrid');
    const membersTable = document.getElementById('membersTable');
    
    if (!membersGrid) return;
    
    // Filtrer les membres
    let filteredMembers = members;
    switch(filter) {
        case 'available':
            filteredMembers = members.filter(m => m.availability >= 50);
            break;
        case 'busy':
            filteredMembers = members.filter(m => m.availability < 50);
            break;
        case 'chef':
            filteredMembers = members.filter(m => m.role === 'chef');
            break;
        case 'membre':
            filteredMembers = members.filter(m => m.role === 'membre');
            break;
    }
    
    // Mettre à jour le compteur
    document.getElementById('memberCount').textContent = filteredMembers.length;
    
    // Afficher la grille
    displayMembersGrid(filteredMembers);
    
    // Afficher le tableau
    displayMembersTable(filteredMembers);
    
    // Mettre à jour les statistiques
    updateStats();
    
    // Mettre à jour les compétences
    updateSkillsDistribution();
    
    // Mettre à jour les top membres
    updateTopMembers();
}

// Afficher les membres en grille
function displayMembersGrid(members) {
    const membersGrid = document.getElementById('membersGrid');
    
    if (!membersGrid) return;
    
    membersGrid.innerHTML = '';
    
    if (members.length === 0) {
        membersGrid.innerHTML = `
            <div class="col-12">
                <div class="text-center py-5">
                    <div class="empty-state-icon mb-4">
                        <i class="fas fa-users"></i>
                    </div>
                    <h4 class="mb-3">Aucun membre trouvé</h4>
                    <p class="text-muted mb-4">Commencez par ajouter votre premier membre d'équipe</p>
                    <button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#addMemberModal">
                        <i class="fas fa-user-plus me-2"></i>Ajouter un membre
                    </button>
                </div>
            </div>
        `;
        return;
    }
    
    members.forEach(member => {
        const memberCard = createMemberCard(member);
        membersGrid.appendChild(memberCard);
    });
}

// Créer une carte de membre
function createMemberCard(member) {
    const col = document.createElement('div');
    col.className = 'col-md-6 col-lg-4 col-xl-3 mb-4';
    
    const availabilityPercentage = member.availability;
    const workloadPercentage = member.currentWorkload || 0;
    const availabilityColor = getAvailabilityColor(availabilityPercentage);
    const workloadColor = getWorkloadColor(workloadPercentage);
    const roleText = member.role === 'chef' ? 'Chef de projet' : 'Membre d\'équipe';
    
    col.innerHTML = `
        <div class="card member-card">
            <div class="member-header">
                <div class="member-actions dropdown">
                    <button class="btn btn-light btn-sm rounded-circle" type="button" data-bs-toggle="dropdown">
                        <i class="fas fa-ellipsis-v"></i>
                    </button>
                    <ul class="dropdown-menu dropdown-menu-end">
                        <li><a class="dropdown-item" href="#" onclick="viewMemberDetails(${member.id})">
                            <i class="fas fa-eye me-2"></i>Voir les détails
                        </a></li>
                        <li><a class="dropdown-item" href="#" onclick="editMember(${member.id})">
                            <i class="fas fa-edit me-2"></i>Modifier
                        </a></li>
                        <li><hr class="dropdown-divider"></li>
                        <li><a class="dropdown-item text-danger" href="#" onclick="deleteMember(${member.id})">
                            <i class="fas fa-trash me-2"></i>Supprimer
                        </a></li>
                    </ul>
                </div>
                
                <div class="member-avatar-large">
                    <img src="${member.avatar || `https://ui-avatars.com/api/?name=${encodeURIComponent(member.firstName + ' ' + member.lastName)}&background=6366f1&color=fff`}" 
                         alt="${member.firstName} ${member.lastName}">
                </div>
                
                <h5 class="member-name">${member.firstName} ${member.lastName}</h5>
                <div class="member-role">
                    <i class="fas ${member.role === 'chef' ? 'fa-crown' : 'fa-user'} me-2"></i>${roleText}
                </div>
            </div>
            
            <div class="member-body">
                <div class="member-info">
                    <div class="info-item">
                        <i class="fas fa-envelope"></i>
                        <span>${member.email}</span>
                    </div>
                    <div class="info-item">
                        <i class="fas fa-phone"></i>
                        <span>${member.phone || 'Non renseigné'}</span>
                    </div>
                </div>
                
                <div class="availability-indicator">
                    <span class="availability-label">Disponibilité</span>
                    <span class="availability-value ${getAvailabilityStatusClass(availabilityPercentage)}">
                        ${availabilityPercentage}%
                    </span>
                </div>
                <div class="availability-bar">
                    <div class="availability-fill" style="width: ${availabilityPercentage}%; background: ${availabilityColor};"></div>
                </div>
                
                <div class="workload-indicator">
                    <div class="workload-header">
                        <span class="workload-label">Charge actuelle</span>
                        <span class="workload-value ${getWorkloadStatusClass(workloadPercentage)}">
                            ${workloadPercentage}%
                        </span>
                    </div>
                    <div class="workload-bar">
                        <div class="workload-fill ${getWorkloadClass(workloadPercentage)}" style="width: ${Math.min(workloadPercentage, 100)}%;"></div>
                    </div>
                </div>
                
                <div class="member-skills">
                    <div class="skills-title">Compétences principales</div>
                    <div class="skills-list">
                        ${member.skills.slice(0, 3).map(skill => `
                            <span class="skill-tag" style="background: ${getSkillColor(skill)}; color: white;">
                                ${getSkillName(skill)}
                            </span>
                        `).join('')}
                        ${member.skills.length > 3 ? `
                            <span class="skill-tag">+${member.skills.length - 3}</span>
                        ` : ''}
                    </div>
                </div>
                
                <div class="member-projects">
                    <div class="projects-title">Projets en cours</div>
                    <div class="projects-list">
                        ${member.projects ? member.projects.slice(0, 2).map(project => `
                            <span class="project-tag">${project}</span>
                        `).join('') : '<span class="text-muted">Aucun projet</span>'}
                        ${member.projects && member.projects.length > 2 ? `
                            <span class="project-tag">+${member.projects.length - 2}</span>
                        ` : ''}
                    </div>
                </div>
            </div>
        </div>
    `;
    
    return col;
}

// Afficher les membres en tableau
function displayMembersTable(members) {
    const membersTable = document.getElementById('membersTable');
    
    if (!membersTable) return;
    
    membersTable.innerHTML = '';
    
    members.forEach(member => {
        const row = document.createElement('tr');
        const roleText = member.role === 'chef' ? 'Chef de projet' : 'Membre d\'équipe';
        
        row.innerHTML = `
            <td>
                <div class="d-flex align-items-center">
                    <img src="${member.avatar || `https://ui-avatars.com/api/?name=${encodeURIComponent(member.firstName + ' ' + member.lastName)}&background=6366f1&color=fff`}" 
                         alt="${member.firstName} ${member.lastName}"
                         style="width: 40px; height: 40px; border-radius: 50%; margin-right: 12px;">
                    <div>
                        <h6 class="mb-0">${member.firstName} ${member.lastName}</h6>
                        <small class="text-muted">${member.email}</small>
                    </div>
                </div>
            </td>
            <td>${roleText}</td>
            <td>
                <div class="d-flex align-items-center">
                    <div class="progress flex-grow-1 me-2" style="height: 6px;">
                        <div class="progress-bar" style="width: ${member.availability}%; background: ${getAvailabilityColor(member.availability)};"></div>
                    </div>
                    <span class="${getAvailabilityStatusClass(member.availability)}">
                        ${member.availability}%
                    </span>
                </div>
            </td>
            <td>
                <div class="d-flex align-items-center">
                    <div class="progress flex-grow-1 me-2" style="height: 6px;">
                        <div class="progress-bar ${getWorkloadClass(member.currentWorkload || 0)}" style="width: ${Math.min(member.currentWorkload || 0, 100)}%;"></div>
                    </div>
                    <span class="${getWorkloadStatusClass(member.currentWorkload || 0)}">
                        ${member.currentWorkload || 0}%
                    </span>
                </div>
            </td>
            <td>
                <div class="skills-list">
                    ${member.skills.slice(0, 2).map(skill => `
                        <span class="skill-tag" style="background: ${getSkillColor(skill)}; color: white;">
                            ${getSkillName(skill)}
                        </span>
                    `).join('')}
                </div>
            </td>
            <td>
                <span class="badge bg-primary">${member.projects ? member.projects.length : 0}</span>
            </td>
            <td>
                <div class="btn-group btn-group-sm">
                    <button class="btn btn-outline-primary" onclick="viewMemberDetails(${member.id})">
                        <i class="fas fa-eye"></i>
                    </button>
                    <button class="btn btn-outline-warning" onclick="editMember(${member.id})">
                        <i class="fas fa-edit"></i>
                    </button>
                    <button class="btn btn-outline-danger" onclick="deleteMember(${member.id})">
                        <i class="fas fa-trash"></i>
                    </button>
                </div>
            </td>
        `;
        
        membersTable.appendChild(row);
    });
}

// Mettre à jour les statistiques
function updateStats() {
    const members = getMembers();
    
    const totalMembers = members.length;
    const activeMembers = members.filter(m => m.availability >= 50).length;
    const avgWorkload = members.reduce((sum, m) => sum + (m.currentWorkload || 0), 0) / totalMembers || 0;
    const totalSkills = new Set(members.flatMap(m => m.skills)).size;
    
    // Mettre à jour les cartes de statistiques
    document.getElementById('totalMembers').textContent = totalMembers;
    document.getElementById('activeMembers').textContent = activeMembers;
    document.getElementById('avgWorkloadCard').textContent = `${avgWorkload.toFixed(0)}%`;
    document.getElementById('totalSkills').textContent = totalSkills;
    
    // Mettre à jour la sidebar
    document.getElementById('memberCount').textContent = totalMembers;
    document.getElementById('availableCount').textContent = activeMembers;
    document.getElementById('busyCount').textContent = totalMembers - activeMembers;
    document.getElementById('avgWorkload').textContent = `${avgWorkload.toFixed(0)}%`;
}

// Mettre à jour la distribution des compétences
function updateSkillsDistribution() {
    const members = getMembers();
    const skillsDistribution = document.getElementById('skillsDistribution');
    
    if (!skillsDistribution) return;
    
    // Compter les compétences
    const skillCounts = {};
    members.forEach(member => {
        member.skills.forEach(skill => {
            skillCounts[skill] = (skillCounts[skill] || 0) + 1;
        });
    });
    
    // Trier par fréquence
    const sortedSkills = Object.entries(skillCounts)
        .sort((a, b) => b[1] - a[1])
        .slice(0, 6);
    
    skillsDistribution.innerHTML = '';
    
    sortedSkills.forEach(([skill, count]) => {
        const percentage = (count / members.length) * 100;
        
        const col = document.createElement('div');
        col.className = 'col-md-6 col-lg-4 mb-3';
        col.innerHTML = `
            <div class="skill-card">
                <div class="skill-header">
                    <div class="skill-icon" style="background: ${getSkillColor(skill)};">
                        <i class="${getSkillIcon(skill)}"></i>
                    </div>
                    <div>
                        <h6 class="skill-name">${getSkillName(skill)}</h6>
                        <div class="skill-count">${count} membres</div>
                    </div>
                </div>
                <div class="skill-progress">
                    <div class="skill-progress-fill" style="width: ${percentage}%; background: ${getSkillColor(skill)};"></div>
                </div>
            </div>
        `;
        
        skillsDistribution.appendChild(col);
    });
}

// Mettre à jour les top membres
function updateTopMembers() {
    const members = getMembers();
    const topMembersContainer = document.getElementById('topMembers');
    
    if (!topMembersContainer) return;
    
    // Trier par nombre de projets et compétences
    const sortedMembers = [...members]
        .sort((a, b) => {
            const aScore = (a.projects?.length || 0) + a.skills.length;
            const bScore = (b.projects?.length || 0) + b.skills.length;
            return bScore - aScore;
        })
        .slice(0, 5);
    
    topMembersContainer.innerHTML = '';
    
    sortedMembers.forEach(member => {
        const topMember = document.createElement('div');
        topMember.className = 'top-member';
        
        topMember.innerHTML = `
            <div class="top-member-avatar">
                <img src="${member.avatar || `https://ui-avatars.com/api/?name=${encodeURIComponent(member.firstName + ' ' + member.lastName)}&background=6366f1&color=fff`}" 
                     alt="${member.firstName} ${member.lastName}">
            </div>
            <div class="top-member-info">
                <div class="top-member-name">${member.firstName} ${member.lastName}</div>
                <div class="top-member-role">${member.role === 'chef' ? 'Chef de projet' : 'Membre d\'équipe'}</div>
            </div>
            <div class="top-member-stats">
                <div class="top-member-projects">${member.projects?.length || 0} projets</div>
                <div class="top-member-workload">${member.currentWorkload || 0}% charge</div>
            </div>
        `;
        
        topMembersContainer.appendChild(topMember);
    });
}

// Configuration des événements
function setupEventListeners() {
    // Formulaire d'ajout de membre
    const addMemberForm = document.getElementById('addMemberForm');
    if (addMemberForm) {
        addMemberForm.addEventListener('submit', handleAddMember);
    }
    
    // Formulaire de modification de membre
    const editMemberForm = document.getElementById('editMemberForm');
    if (editMemberForm) {
        editMemberForm.addEventListener('submit', handleEditMember);
    }
    
    // Filtres
    const filterButtons = document.querySelectorAll('[data-filter]');
    filterButtons.forEach(button => {
        button.addEventListener('click', function(e) {
            e.preventDefault();
            const filter = this.getAttribute('data-filter');
            loadMembers(filter);
            
            // Mettre à jour le bouton de filtre actif
            document.querySelectorAll('[data-filter]').forEach(btn => {
                btn.classList.remove('active');
            });
            this.classList.add('active');
        });
    });
    
    // Recherche
    const searchInput = document.querySelector('.search-input');
    if (searchInput) {
        searchInput.addEventListener('input', handleSearch);
    }
}

// Gestionnaires d'événements
function handleAddMember(e) {
    e.preventDefault();
    
    // Récupérer les compétences sélectionnées
    const selectedSkills = [];
    document.querySelectorAll('.skills-selector input:checked').forEach(checkbox => {
        selectedSkills.push(checkbox.value);
    });
    
    if (selectedSkills.length === 0) {
        alert('Veuillez sélectionner au moins une compétence');
        return;
    }
    
    const memberData = {
        id: Date.now(),
        firstName: document.getElementById('memberFirstName').value,
        lastName: document.getElementById('memberLastName').value,
        email: document.getElementById('memberEmail').value,
        role: document.getElementById('memberRole').value,
        availability: parseInt(document.getElementById('memberAvailability').value),
        skills: selectedSkills,
        currentWorkload: 0,
        projects: [],
        notes: document.getElementById('memberNotes').value,
        createdAt: new Date().toISOString()
    };
    
    // Sauvegarder le membre
    saveMember(memberData);
    
    // Fermer le modal
    const modal = bootstrap.Modal.getInstance(document.getElementById('addMemberModal'));
    modal.hide();
    
    // Réinitialiser le formulaire
    e.target.reset();
    
    // Recharger les membres
    loadMembers();
    
    // Afficher une notification
    showToast('Membre ajouté avec succès!', 'success');
}

function handleEditMember(e) {
    e.preventDefault();
    
    const memberId = parseInt(document.getElementById('editMemberId').value);
    const member = getMemberById(memberId);
    
    if (!member) return;
    
    // Récupérer les compétences sélectionnées
    const selectedSkills = [];
    document.querySelectorAll('#editMemberForm .skills-selector input:checked').forEach(checkbox => {
        selectedSkills.push(checkbox.value);
    });
    
    // Mettre à jour le membre
    member.firstName = document.getElementById('editFirstName').value;
    member.lastName = document.getElementById('editLastName').value;
    member.email = document.getElementById('editEmail').value;
    member.role = document.getElementById('editRole').value;
    member.availability = parseInt(document.getElementById('editAvailability').value);
    member.skills = selectedSkills;
    member.notes = document.getElementById('editNotes').value;
    
    // Sauvegarder
    updateMember(member);
    
    // Fermer le modal
    const modal = bootstrap.Modal.getInstance(document.getElementById('editMemberModal'));
    modal.hide();
    
    // Recharger les membres
    loadMembers();
    
    // Afficher une notification
    showToast('Membre modifié avec succès!', 'success');
}

function handleSearch(e) {
    const searchTerm = e.target.value.toLowerCase();
    const members = getMembers();
    
    if (!searchTerm) {
        loadMembers();
        return;
    }
    
    const filteredMembers = members.filter(member => 
        member.firstName.toLowerCase().includes(searchTerm) ||
        member.lastName.toLowerCase().includes(searchTerm) ||
        member.email.toLowerCase().includes(searchTerm) ||
        member.skills.some(skill => getSkillName(skill).toLowerCase().includes(searchTerm))
    );
    
    displayMembersGrid(filteredMembers);
    displayMembersTable(filteredMembers);
}

// Fonctions de gestion des membres
function viewMemberDetails(memberId) {
    const member = getMemberById(memberId);
    if (!member) return;
    
    const modalTitle = document.getElementById('memberDetailsTitle');
    const modalContent = document.getElementById('memberDetailsContent');
    
    modalTitle.textContent = `${member.firstName} ${member.lastName}`;
    
    const roleText = member.role === 'chef' ? 'Chef de projet' : 'Membre d\'équipe';
    const availabilityColor = getAvailabilityColor(member.availability);
    const workloadColor = getWorkloadColor(member.currentWorkload || 0);
    
    modalContent.innerHTML = `
        <div class="row">
            <div class="col-md-4">
                <div class="text-center mb-4">
                    <div class="member-avatar-large mb-3" style="width: 120px; height: 120px; margin: 0 auto;">
                        <img src="${member.avatar || `https://ui-avatars.com/api/?name=${encodeURIComponent(member.firstName + ' ' + member.lastName)}&background=6366f1&color=fff`}" 
                             alt="${member.firstName} ${member.lastName}"
                             style="width: 100%; height: 100%; object-fit: cover;">
                    </div>
                    <h4>${member.firstName} ${member.lastName}</h4>
                    <p class="text-muted mb-0">
                        <i class="fas ${member.role === 'chef' ? 'fa-crown' : 'fa-user'} me-2"></i>${roleText}
                    </p>
                </div>
                
                <div class="card mb-4">
                    <div class="card-body">
                        <h6 class="card-title">Informations de contact</h6>
                        <ul class="list-group list-group-flush">
                            <li class="list-group-item d-flex justify-content-between px-0">
                                <span><i class="fas fa-envelope me-2"></i>Email:</span>
                                <strong>${member.email}</strong>
                            </li>
                            <li class="list-group-item d-flex justify-content-between px-0">
                                <span><i class="fas fa-phone me-2"></i>Téléphone:</span>
                                <strong>${member.phone || 'Non renseigné'}</strong>
                            </li>
                            <li class="list-group-item d-flex justify-content-between px-0">
                                <span><i class="fas fa-calendar me-2"></i>Ajouté le:</span>
                                <strong>${formatDate(member.createdAt)}</strong>
                            </li>
                        </ul>
                    </div>
                </div>
                
                <div class="card">
                    <div class="card-body">
                        <h6 class="card-title">Statistiques</h6>
                        <div class="row text-center">
                            <div class="col-6 mb-3">
                                <div class="stat-number">${member.projects?.length || 0}</div>
                                <div class="stat-label">Projets</div>
                            </div>
                            <div class="col-6 mb-3">
                                <div class="stat-number">${member.skills.length}</div>
                                <div class="stat-label">Compétences</div>
                            </div>
                            <div class="col-6">
                                <div class="stat-number">${member.availability}%</div>
                                <div class="stat-label">Disponibilité</div>
                            </div>
                            <div class="col-6">
                                <div class="stat-number">${member.currentWorkload || 0}%</div>
                                <div class="stat-label">Charge</div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            
            <div class="col-md-8">
                <div class="card mb-4">
                    <div class="card-body">
                        <h6 class="card-title">Disponibilité et charge</h6>
                        <div class="row">
                            <div class="col-md-6 mb-4">
                                <h6>Disponibilité</h6>
                                <div class="d-flex align-items-center mb-2">
                                    <div class="progress flex-grow-1 me-3" style="height: 10px;">
                                        <div class="progress-bar" style="width: ${member.availability}%; background: ${availabilityColor};"></div>
                                    </div>
                                    <span class="fw-bold">${member.availability}%</span>
                                </div>
                                <small class="text-muted">Capacité actuelle à prendre de nouvelles tâches</small>
                            </div>
                            <div class="col-md-6 mb-4">
                                <h6>Charge actuelle</h6>
                                <div class="d-flex align-items-center mb-2">
                                    <div class="progress flex-grow-1 me-3" style="height: 10px;">
                                        <div class="progress-bar ${getWorkloadClass(member.currentWorkload || 0)}" 
                                             style="width: ${Math.min(member.currentWorkload || 0, 100)}%;"></div>
                                    </div>
                                    <span class="fw-bold">${member.currentWorkload || 0}%</span>
                                </div>
                                <small class="text-muted">Charge de travail actuelle sur les projets</small>
                            </div>
                        </div>
                    </div>
                </div>
                
                <div class="card mb-4">
                    <div class="card-body">
                        <h6 class="card-title">Compétences</h6>
                        <div class="skills-list d-flex flex-wrap gap-2">
                            ${member.skills.map(skill => `
                                <span class="skill-tag" style="background: ${getSkillColor(skill)}; color: white; padding: 8px 16px; font-size: 14px;">
                                    <i class="${getSkillIcon(skill)} me-2"></i>${getSkillName(skill)}
                                </span>
                            `).join('')}
                        </div>
                    </div>
                </div>
                
                ${member.projects && member.projects.length > 0 ? `
                    <div class="card">
                        <div class="card-body">
                            <h6 class="card-title">Projets assignés</h6>
                            <div class="table-responsive">
                                <table class="table table-hover">
                                    <thead>
                                        <tr>
                                            <th>Projet</th>
                                            <th>Rôle</th>
                                            <th>Date de début</th>
                                            <th>Statut</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        ${member.projects.map(project => `
                                            <tr>
                                                <td>${project.name || project}</td>
                                                <td><span class="badge bg-primary">${project.role || 'Membre'}</span></td>
                                                <td>${project.startDate || 'N/A'}</td>
                                                <td><span class="badge bg-success">Actif</span></td>
                                            </tr>
                                        `).join('')}
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                ` : ''}
                
                ${member.notes ? `
                    <div class="card mt-4">
                        <div class="card-body">
                            <h6 class="card-title">Notes</h6>
                            <p class="card-text">${member.notes}</p>
                        </div>
                    </div>
                ` : ''}
            </div>
        </div>
    `;
    
    const modal = new bootstrap.Modal(document.getElementById('memberDetailsModal'));
    modal.show();
}

function editMember(memberId) {
    const member = getMemberById(memberId);
    if (!member) return;
    
    const modal = document.getElementById('editMemberModal');
    const form = modal.querySelector('.modal-body');
    
    form.innerHTML = `
        <div class="row">
            <div class="col-md-6 mb-3">
                <label for="editFirstName" class="form-label">Prénom *</label>
                <input type="text" class="form-control" id="editFirstName" value="${member.firstName}" required>
            </div>
            <div class="col-md-6 mb-3">
                <label for="editLastName" class="form-label">Nom *</label>
                <input type="text" class="form-control" id="editLastName" value="${member.lastName}" required>
            </div>
        </div>
        
        <div class="mb-3">
            <label for="editEmail" class="form-label">Email *</label>
            <input type="email" class="form-control" id="editEmail" value="${member.email}" required>
        </div>
        
        <div class="row mb-3">
            <div class="col-md-6">
                <label for="editRole" class="form-label">Rôle *</label>
                <select class="form-select" id="editRole" required>
                    <option value="chef" ${member.role === 'chef' ? 'selected' : ''}>Chef de projet</option>
                    <option value="membre" ${member.role === 'membre' ? 'selected' : ''}>Membre d'équipe</option>
                </select>
            </div>
            <div class="col-md-6">
                <label for="editAvailability" class="form-label">Disponibilité *</label>
                <select class="form-select" id="editAvailability" required>
                    <option value="100" ${member.availability === 100 ? 'selected' : ''}>Disponible (100%)</option>
                    <option value="75" ${member.availability === 75 ? 'selected' : ''}>Partiellement disponible (75%)</option>
                    <option value="50" ${member.availability === 50 ? 'selected' : ''}>Limité (50%)</option>
                    <option value="25" ${member.availability === 25 ? 'selected' : ''}>Très limité (25%)</option>
                    <option value="0" ${member.availability === 0 ? 'selected' : ''}>Non disponible (0%)</option>
                </select>
            </div>
        </div>
        
        <div class="mb-4">
            <label class="form-label mb-3">Compétences *</label>
            <div class="skills-selector">
                <div class="row">
                    <div class="col-md-6 mb-2">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" value="dev" id="editSkillDev" ${member.skills.includes('dev') ? 'checked' : ''}>
                            <label class="form-check-label skill-tag" for="editSkillDev">
                                <i class="fas fa-code me-2"></i>Développement
                            </label>
                        </div>
                    </div>
                    <div class="col-md-6 mb-2">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" value="design" id="editSkillDesign" ${member.skills.includes('design') ? 'checked' : ''}>
                            <label class="form-check-label skill-tag" for="editSkillDesign">
                                <i class="fas fa-paint-brush me-2"></i>Design
                            </label>
                        </div>
                    </div>
                    <div class="col-md-6 mb-2">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" value="marketing" id="editSkillMarketing" ${member.skills.includes('marketing') ? 'checked' : ''}>
                            <label class="form-check-label skill-tag" for="editSkillMarketing">
                                <i class="fas fa-bullhorn me-2"></i>Marketing
                            </label>
                        </div>
                    </div>
                    <div class="col-md-6 mb-2">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" value="gestion" id="editSkillGestion" ${member.skills.includes('gestion') ? 'checked' : ''}>
                            <label class="form-check-label skill-tag" for="editSkillGestion">
                                <i class="fas fa-chart-line me-2"></i>Gestion de projet
                            </label>
                        </div>
                    </div>
                    <div class="col-md-6 mb-2">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" value="test" id="editSkillTest" ${member.skills.includes('test') ? 'checked' : ''}>
                            <label class="form-check-label skill-tag" for="editSkillTest">
                                <i class="fas fa-vial me-2"></i>Tests
                            </label>
                        </div>
                    </div>
                    <div class="col-md-6 mb-2">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" value="support" id="editSkillSupport" ${member.skills.includes('support') ? 'checked' : ''}>
                            <label class="form-check-label skill-tag" for="editSkillSupport">
                                <i class="fas fa-headset me-2"></i>Support
                            </label>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <div class="mb-3">
            <label for="editNotes" class="form-label">Notes additionnelles</label>
            <textarea class="form-control" id="editNotes" rows="3">${member.notes || ''}</textarea>
        </div>
    `;
    
    document.getElementById('editMemberId').value = memberId;
    
    const bsModal = new bootstrap.Modal(modal);
    bsModal.show();
}

function deleteMember(memberId) {
    if (confirm('Êtes-vous sûr de vouloir supprimer ce membre ? Cette action est irréversible.')) {
        const members = getMembers();
        const updatedMembers = members.filter(m => m.id !== memberId);
        
        localStorage.setItem('members', JSON.stringify(updatedMembers));
        
        // Recharger les membres
        loadMembers();
        
        showToast('Membre supprimé avec succès!', 'success');
    }
}

// Fonctions utilitaires
function getMembers() {
    let members = JSON.parse(localStorage.getItem('members'));
    
    if (!members || members.length === 0) {
        members = generateSampleMembers();
        localStorage.setItem('members', JSON.stringify(members));
    }
    
    return members;
}

function getMemberById(id) {
    const members = getMembers();
    return members.find(m => m.id === id);
}

function saveMember(member) {
    const members = getMembers();
    members.push(member);
    localStorage.setItem('members', JSON.stringify(members));
}

function updateMember(updatedMember) {
    const members = getMembers();
    const index = members.findIndex(m => m.id === updatedMember.id);
    
    if (index !== -1) {
        members[index] = updatedMember;
        localStorage.setItem('members', JSON.stringify(members));
    }
}

function getAvailabilityColor(percentage) {
    if (percentage >= 75) return '#10b981';
    if (percentage >= 50) return '#f59e0b';
    return '#ef4444';
}

function getAvailabilityStatusClass(percentage) {
    if (percentage >= 75) return 'status-available';
    if (percentage >= 50) return 'status-busy';
    return 'status-unavailable';
}

function getWorkloadColor(percentage) {
    if (percentage <= 50) return '#10b981';
    if (percentage <= 75) return '#f59e0b';
    if (percentage <= 90) return '#ef4444';
    return '#8b5cf6';
}

function getWorkloadClass(percentage) {
    if (percentage <= 50) return 'workload-low';
    if (percentage <= 75) return 'workload-medium';
    if (percentage <= 90) return 'workload-high';
    return 'workload-critical';
}

function getWorkloadStatusClass(percentage) {
    if (percentage <= 50) return 'status-available';
    if (percentage <= 75) return 'status-busy';
    return 'status-unavailable';
}

function getSkillColor(skill) {
    const colors = {
        'dev': '#3b82f6',
        'design': '#8b5cf6',
        'marketing': '#ec4899',
        'gestion': '#10b981',
        'test': '#f59e0b',
        'support': '#6366f1'
    };
    
    return colors[skill] || '#64748b';
}

function getSkillName(skill) {
    const names = {
        'dev': 'Développement',
        'design': 'Design',
        'marketing': 'Marketing',
        'gestion': 'Gestion de projet',
        'test': 'Tests',
        'support': 'Support'
    };
    
    return names[skill] || skill;
}

function getSkillIcon(skill) {
    const icons = {
        'dev': 'fas fa-code',
        'design': 'fas fa-paint-brush',
        'marketing': 'fas fa-bullhorn',
        'gestion': 'fas fa-chart-line',
        'test': 'fas fa-vial',
        'support': 'fas fa-headset'
    };
    
    return icons[skill] || 'fas fa-star';
}

function formatDate(dateString) {
    if (!dateString) return 'Non définie';
    const date = new Date(dateString);
    return date.toLocaleDateString('fr-FR');
}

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
        },
        {
            id: 5,
            firstName: 'Julie',
            lastName: 'Robert',
            email: 'julie.robert@protask.com',
            role: 'membre',
            availability: 25,
            skills: ['test', 'support'],
            currentWorkload: 90,
            projects: ['Application mobile'],
            phone: '+33 6 56 78 90 12',
            notes: 'Testeuse QA avec spécialisation en automatisation',
            createdAt: '2023-05-15'
        }
    ];
}