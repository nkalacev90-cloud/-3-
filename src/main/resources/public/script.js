(function () {
    'use strict';

    // ========== НАСТРОЙКИ ==========
    // Если страница открыта с самого бэкенда (http://localhost:7070/), запросы идут на тот же адрес.
    // Если фронт запущен отдельно (Live Server и т.п.), обращаемся к бэкенду по полному адресу.
    const API_BASE = (location.protocol.startsWith('http') && location.port === '7070')
        ? '' : 'http://localhost:7070';
    const ADMIN_PASSWORD = 'admin123';

    console.log('[helpdesk] script started');

    // ========== БЕЗОПАСНЫЙ ПОИСК ЭЛЕМЕНТОВ ==========
    function $(id) { return document.getElementById(id); }

    const loginScreen = $('loginScreen');
    const userOptionRadio = document.querySelector('input[name="role"][value="user"]');
    const adminOptionRadio = document.querySelector('input[name="role"][value="admin"]');
    const userOptionLabel = $('userOption');
    const adminOptionLabel = $('adminOption');
    const passwordField = $('passwordField');
    const passwordInput = $('adminPassword');
    const togglePasswordBtn = $('togglePasswordBtn');
    const loginBtn = $('loginBtn');
    const userNameInput = $('userName');
    const messageBox = $('messageBox');

    const userPanel = $('userPanel');
    const adminPanel = $('adminPanel');
    const userTabs = $('userTabs');

    const taskForm = $('taskForm');
    const taskTitle = $('taskTitle');
    const taskDesc = $('taskDesc');
    const taskPriority = $('taskPriority');
    const taskCategory = $('taskCategory');
    const taskAudience = $('taskAudience');
    const createMessage = $('createMessage');
    const createTicketBtn = $('createTicketBtn');

    const userTaskList = $('userTaskList');
    const userTaskCount = $('userTaskCount');
    const userSearchInput = $('userSearchInput');
    const userStatusFilter = $('userStatusFilter');
    const userLogoutBtn = $('userLogoutBtn');

    const adminTaskList = $('adminTaskList');
    const adminTaskCount = $('adminTaskCount');
    const adminSearchInput = $('adminSearchInput');
    const adminStatusFilter = $('adminStatusFilter');
    const adminCategoryFilter = $('adminCategoryFilter');
    const adminPriorityFilter = $('adminPriorityFilter');
    const adminAudienceFilter = $('adminAudienceFilter');
    const adminRefreshBtn = $('adminRefreshBtn');
    const adminLogoutBtn = $('adminLogoutBtn');

    const ticketModal = $('ticketModal');
    const modalTitle = $('modalTitle');
    const modalCloseBtn = $('modalCloseBtn');
    const modalInfo = $('modalInfo');
    const modalStatusSelect = $('modalStatusSelect');
    const modalStatusApply = $('modalStatusApply');
    const modalAssigneeInput = $('modalAssigneeInput');
    const modalAssigneeApply = $('modalAssigneeApply');
    const modalComments = $('modalComments');
    const modalCommentInput = $('modalCommentInput');
    const modalCommentAdd = $('modalCommentAdd');
    const modalHistory = $('modalHistory');
    const modalMessage = $('modalMessage');

    // Проверка, что все критичные элементы на месте
    const missing = [];
    if (!taskForm) missing.push('taskForm');
    if (!createTicketBtn) missing.push('createTicketBtn');
    if (!taskTitle) missing.push('taskTitle');
    if (!taskDesc) missing.push('taskDesc');
    if (!taskAudience) missing.push('taskAudience');
    if (missing.length) {
        console.error('[helpdesk] missing DOM elements:', missing);
    }

    // ========== СОСТОЯНИЕ ==========
    let tasks = [];
    let currentTicketId = null;
    let currentRole = 'user';
    let currentUserName = '';
    let currentTicketStatus = null;

    // ========== УТИЛИТЫ ==========
    function clearMessage(el) { if (!el) return; el.className = 'message'; el.textContent = ''; }
    function showMessage(el, text, type) { if (!el) return; el.textContent = text; el.className = 'message ' + type; }
    function clearGlobalMessage() { clearMessage(messageBox); }
    function showGlobalMessage(text, type) { showMessage(messageBox, text, type); }
    function clearCreateMessage() { clearMessage(createMessage); }
    function showCreateMessage(text, type) { showMessage(createMessage, text, type); }
    function clearModalMessage() { clearMessage(modalMessage); }
    function showModalMessage(text, type) { showMessage(modalMessage, text, type); }

    function escapeHtml(text) {
        if (text == null) return '';
        const div = document.createElement('div');
        div.textContent = String(text);
        return div.innerHTML;
    }

    function formatDate(iso) {
        if (!iso) return '—';
        try {
            const d = new Date(iso);
            if (isNaN(d.getTime())) return iso;
            return d.toLocaleDateString('ru-RU', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' });
        } catch (e) { return iso; }
    }

    function toBackendPriority(ru) {
        return ({ 'Низкий': 'LOW', 'Средний': 'MEDIUM', 'Высокий': 'HIGH', 'Критический': 'CRITICAL' })[ru] || String(ru || '').toUpperCase();
    }
    function toBackendCategory(ru) {
        return ({ 'Проблема': 'TECHNICAL_PROBLEM', 'Оборудование': 'EQUIPMENT', 'ПО': 'SOFTWARE', 'Сеть': 'NETWORK', 'Доступы': 'ACCESS', 'Другое': 'OTHER' })[ru] || String(ru || '').toUpperCase();
    }

    // Статусы бэкенда: NEW -> IN_PROGRESS -> RESOLVED -> CLOSED (допустимые переходы приходят в ticket.allowedStatuses)
    const STATUS_LABELS = { NEW: 'Новая', IN_PROGRESS: 'В работе', RESOLVED: 'Решена', CLOSED: 'Закрыта' };
    const PRIORITY_LABELS = { LOW: 'Низкий', MEDIUM: 'Средний', HIGH: 'Высокий', CRITICAL: 'Критический' };
    const CATEGORY_LABELS = {
        TECHNICAL_PROBLEM: 'Техническая проблема', EQUIPMENT: 'Оборудование', SOFTWARE: 'Программное обеспечение',
        NETWORK: 'Сеть и интернет', ACCESS: 'Доступы', OTHER: 'Другое'
    };
    const HISTORY_FIELD_LABELS = { status: 'Статус', assignee: 'Исполнитель' };

    function statusLabel(s) {
        const up = String(s || '').toUpperCase();
        return STATUS_LABELS[up] || up || '—';
    }
    function priorityLabel(p) { const up = String(p || '').toUpperCase(); return PRIORITY_LABELS[up] || up || '—'; }
    function categoryLabel(c) { const up = String(c || '').toUpperCase(); return CATEGORY_LABELS[up] || up || '—'; }
    // заявка завершена (решена или закрыта)
    function isResolved(s) { const up = String(s || '').toUpperCase(); return up === 'RESOLVED' || up === 'CLOSED'; }

    function getField(obj, key) {
        if (!obj) return undefined;
        if (obj[key] !== undefined) return obj[key];
        const snake = key.replace(/[A-Z]/g, m => '_' + m.toLowerCase());
        if (obj[snake] !== undefined) return obj[snake];
        return undefined;
    }

    // ========== API ==========
    async function apiRequest(method, path, body) {
        const opts = { method, headers: {} };
        if (body !== undefined) {
            opts.headers['Content-Type'] = 'application/json';
            opts.body = JSON.stringify(body);
        }
        let resp;
        try {
            resp = await fetch(API_BASE + path, opts);
        } catch (e) {
            throw new Error('Нет связи с сервером. Проверьте, что бэкенд запущен на ' + API_BASE);
        }
        if (resp.status === 204) return null;
        const text = await resp.text();
        let data = null;
        if (text) { try { data = JSON.parse(text); } catch (e) { data = null; } }
        if (!resp.ok) {
            const msg = (data && (data.message || data.error)) ? (data.message || data.error) : `Ошибка ${resp.status}`;
            const err = new Error(msg);
            err.status = resp.status;
            throw err;
        }
        return data;
    }

    async function searchTickets(filters) {
        const qs = new URLSearchParams();
        if (filters.status) qs.set('status', filters.status);
        if (filters.category) qs.set('category', filters.category);
        if (filters.assignee) qs.set('assignee', filters.assignee);
        if (filters.q) qs.set('q', filters.q);
        const query = qs.toString();
        const list = await apiRequest('GET', '/api/tickets' + (query ? '?' + query : ''));
        return Array.isArray(list) ? list : [];
    }
    async function createTicket(payload) { return apiRequest('POST', '/api/tickets', payload); }
    async function getTicket(id) { return apiRequest('GET', `/api/tickets/${id}`); }
    async function changeTicketStatus(id, status) { return apiRequest('PATCH', `/api/tickets/${id}/status`, { status, changedBy: currentUserName }); }
    async function assignTicket(id, assignee) { return apiRequest('PATCH', `/api/tickets/${id}/assignee`, { assignee, changedBy: currentUserName }); }
    async function getComments(id) { return apiRequest('GET', `/api/tickets/${id}/comments`); }
    async function addComment(id, payload) { return apiRequest('POST', `/api/tickets/${id}/comments`, payload); }
    async function getHistory(id) { return apiRequest('GET', `/api/tickets/${id}/history`); }

    // ========== РЕНДЕР ==========
    function renderTaskCard(task, isAdmin) {
        const id = getField(task, 'id');
        const title = getField(task, 'title');
        const description = getField(task, 'description');
        const priority = getField(task, 'priority');
        const category = getField(task, 'category');
        const audience = getField(task, 'audience');
        const status = getField(task, 'status');
        const createdAt = getField(task, 'createdAt');
        const assignee = getField(task, 'assignee');
        const author = getField(task, 'author');
        const resolved = isResolved(status);

        return `
            <div class="task-item" data-id="${escapeHtml(id)}">
                <div class="task-info">
                    <div class="task-title">${escapeHtml(title)}</div>
                    <div class="task-desc">${escapeHtml(description)}</div>
                    <div class="task-meta">
                        <span>${formatDate(createdAt)}</span>
                        ${author ? `<span>Автор: ${escapeHtml(author)}</span>` : ''}
                        <span>Приоритет: ${escapeHtml(priorityLabel(priority))}</span>
                        <span>Категория: ${escapeHtml(categoryLabel(category))}</span>
                        <span>Аудитория: ${escapeHtml(audience || '—')}</span>
                        ${assignee ? `<span>Исполнитель: ${escapeHtml(assignee)}</span>` : ''}
                    </div>
                </div>
                <div style="display:flex;flex-direction:column;gap:6px;align-items:flex-end;">
                    <div class="task-status ${resolved ? 'resolved' : 'open'}">${statusLabel(status)}</div>
                    ${isAdmin ? `<button type="button" class="open-ticket-btn btn btn-secondary" data-id="${escapeHtml(id)}" style="height:28px;padding:0 10px;font-size:12px;">Открыть</button>` : ''}
                </div>
            </div>
        `;
    }

    function applyUserFilters(list) {
        const q = (userSearchInput.value || '').trim().toLowerCase();
        const status = userStatusFilter.value;
        return list.filter(t => {
            const st = String(getField(t, 'status') || '').toUpperCase();
            if (status !== 'all' && st !== status) return false;
            if (q) {
                const title = String(getField(t, 'title') || '').toLowerCase();
                const desc = String(getField(t, 'description') || '').toLowerCase();
                if (!title.includes(q) && !desc.includes(q)) return false;
            }
            return true;
        });
    }

    function renderUserTasks() {
        const filtered = applyUserFilters(tasks);
        if (userTaskCount) userTaskCount.textContent = String(filtered.length);
        if (!userTaskList) return;
        if (filtered.length === 0) {
            userTaskList.innerHTML = '<div class="empty-state">Заявок не найдено</div>';
            return;
        }
        const sorted = [...filtered].sort((a, b) =>
            new Date(getField(b, 'createdAt') || 0) - new Date(getField(a, 'createdAt') || 0)
        );
        userTaskList.innerHTML = sorted.map(t => renderTaskCard(t, false)).join('');
    }

    function applyAdminFilters(list) {
        const q = (adminSearchInput.value || '').trim().toLowerCase();
        const status = adminStatusFilter.value;
        const category = adminCategoryFilter.value;
        const priority = adminPriorityFilter.value;
        const audience = adminAudienceFilter.value;
        return list.filter(t => {
            const st = String(getField(t, 'status') || '').toUpperCase();
            const cat = String(getField(t, 'category') || '').toUpperCase();
            const prio = String(getField(t, 'priority') || '').toUpperCase();
            const aud = String(getField(t, 'audience') || '');
            if (status !== 'all' && st !== status) return false;
            if (category !== 'all' && cat !== category) return false;
            if (priority !== 'all' && prio !== priority) return false;
            const audQuery = audience.trim().toLowerCase();
            if (audQuery && !aud.toLowerCase().includes(audQuery)) return false;
            if (q) {
                const title = String(getField(t, 'title') || '').toLowerCase();
                const desc = String(getField(t, 'description') || '').toLowerCase();
                const assignee = String(getField(t, 'assignee') || '').toLowerCase();
                if (!title.includes(q) && !desc.includes(q) && !assignee.includes(q)) return false;
            }
            return true;
        });
    }

    function renderAdminTasks() {
        const filtered = applyAdminFilters(tasks);
        if (adminTaskCount) adminTaskCount.textContent = String(filtered.length);
        if (!adminTaskList) return;
        if (filtered.length === 0) {
            adminTaskList.innerHTML = '<div class="empty-state">Заявок не найдено</div>';
            return;
        }
        const sorted = [...filtered].sort((a, b) => {
            const sa = String(getField(a, 'status') || '').toUpperCase();
            const sb = String(getField(b, 'status') || '').toUpperCase();
            if (isResolved(sa) !== isResolved(sb)) return isResolved(sa) ? 1 : -1;
            return new Date(getField(b, 'createdAt') || 0) - new Date(getField(a, 'createdAt') || 0);
        });
        adminTaskList.innerHTML = sorted.map(t => renderTaskCard(t, true)).join('');
    }

    function bindTaskClickHandlers() {
        [userTaskList, adminTaskList].forEach(container => {
            if (!container) return;
            container.addEventListener('click', function (e) {
                const btn = e.target.closest('.open-ticket-btn');
                if (btn) {
                    e.stopPropagation();
                    openTicketModal(btn.getAttribute('data-id'));
                    return;
                }
                const item = e.target.closest('.task-item');
                if (item) openTicketModal(item.getAttribute('data-id'));
            });
        });
    }

    // ========== МОДАЛКА ==========
    async function openTicketModal(id) {
        if (!ticketModal) return;
        currentTicketId = id;
        ticketModal.style.display = 'flex';
        clearModalMessage();
        if (modalTitle) modalTitle.textContent = 'Заявка #' + id;
        if (modalComments) modalComments.innerHTML = '<div class="modal-empty">Загрузка...</div>';
        if (modalHistory) modalHistory.innerHTML = '<div class="modal-empty">Загрузка...</div>';
        if (modalInfo) modalInfo.innerHTML = 'Загрузка...';

        try {
            const [ticket, comments, history] = await Promise.all([
                getTicket(id),
                getComments(id).catch(() => []),
                getHistory(id).catch(() => [])
            ]);

            if (modalInfo) {
                modalInfo.innerHTML = `
                    <div><strong>${escapeHtml(getField(ticket, 'title') || '')}</strong></div>
                    <div style="margin-top:4px;">${escapeHtml(getField(ticket, 'description') || '')}</div>
                    <div class="meta-row">
                        <span>Автор: ${escapeHtml(getField(ticket, 'author') || '—')}</span>
                        <span>Приоритет: ${escapeHtml(priorityLabel(getField(ticket, 'priority')))}</span>
                        <span>Категория: ${escapeHtml(categoryLabel(getField(ticket, 'category')))}</span>
                        <span>Аудитория: ${escapeHtml(getField(ticket, 'audience') || '—')}</span>
                        <span>Создана: ${formatDate(getField(ticket, 'createdAt'))}</span>
                    </div>
                `;
            }

            const st = String(getField(ticket, 'status') || 'NEW').toUpperCase();
            currentTicketStatus = st;
            if (modalStatusSelect) {
                const allowed = Array.isArray(ticket.allowedStatuses) ? ticket.allowedStatuses : [];
                const options = [st, ...allowed.filter(x => x !== st)];
                modalStatusSelect.innerHTML = options
                    .map(x => `<option value="${escapeHtml(x)}">${escapeHtml(statusLabel(x))}</option>`).join('');
                modalStatusSelect.value = st;
                modalStatusSelect.disabled = allowed.length === 0;
                if (modalStatusApply) modalStatusApply.disabled = allowed.length === 0;
            }
            if (modalAssigneeInput) modalAssigneeInput.value = getField(ticket, 'assignee') || '';

            const commentList = Array.isArray(comments) ? comments : [];
            if (modalComments) {
                if (commentList.length === 0) {
                    modalComments.innerHTML = '<div class="modal-empty">Комментариев пока нет</div>';
                } else {
                    modalComments.innerHTML = commentList.map(c => `
                        <div class="modal-comment">
                            <div>${escapeHtml(getField(c, 'text') || '')}</div>
                            <div class="comment-meta">${formatDate(getField(c, 'createdAt'))}${getField(c, 'author') ? ' · ' + escapeHtml(getField(c, 'author')) : ''}</div>
                        </div>
                    `).join('');
                }
            }

            const historyList = Array.isArray(history) ? history : [];
            if (modalHistory) {
                if (historyList.length === 0) {
                    modalHistory.innerHTML = '<div class="modal-empty">История пуста</div>';
                } else {
                    modalHistory.innerHTML = historyList.map(h => {
                        const field = getField(h, 'field');
                        const action = HISTORY_FIELD_LABELS[field] || field || 'Изменение';
                        const fmt = v => (v == null || v === '') ? null : (field === 'status' ? statusLabel(v) : v);
                        const oldV = fmt(getField(h, 'oldValue'));
                        const newV = fmt(getField(h, 'newValue'));
                        const who = getField(h, 'changedBy') || '';
                        return `
                            <div class="modal-history-item">
                                <div><strong>${escapeHtml(action)}</strong>${oldV || newV ? `: ${escapeHtml(oldV || '—')} → ${escapeHtml(newV || '—')}` : ''}</div>
                                <div class="history-meta">${formatDate(getField(h, 'changedAt'))}${who ? ' · ' + escapeHtml(who) : ''}</div>
                            </div>
                        `;
                    }).join('');
                }
            }
        } catch (err) {
            showModalMessage('Не удалось загрузить заявку: ' + err.message, 'error');
        }
    }

    if (modalCloseBtn) modalCloseBtn.addEventListener('click', () => {
        ticketModal.style.display = 'none';
        currentTicketId = null;
    });
    if (ticketModal) ticketModal.addEventListener('click', (e) => {
        if (e.target === ticketModal) {
            ticketModal.style.display = 'none';
            currentTicketId = null;
        }
    });

    if (modalStatusApply) modalStatusApply.addEventListener('click', async () => {
        if (!currentTicketId) return;
        clearModalMessage();
        if (modalStatusSelect.value === currentTicketStatus) {
            showModalMessage('Выберите новый статус', 'error');
            return;
        }
        try {
            await changeTicketStatus(currentTicketId, modalStatusSelect.value);
            await loadAllTasks();
            await openTicketModal(currentTicketId);
        } catch (err) {
            showModalMessage('Ошибка: ' + err.message, 'error');
        }
    });

    if (modalAssigneeApply) modalAssigneeApply.addEventListener('click', async () => {
        if (!currentTicketId) return;
        clearModalMessage();
        const assignee = modalAssigneeInput.value.trim();
        if (!assignee) { showModalMessage('Введите имя исполнителя', 'error'); return; }
        try {
            await assignTicket(currentTicketId, assignee);
            await loadAllTasks();
            await openTicketModal(currentTicketId);
        } catch (err) {
            showModalMessage('Ошибка: ' + err.message, 'error');
        }
    });

    if (modalCommentAdd) modalCommentAdd.addEventListener('click', async () => {
        if (!currentTicketId) return;
        clearModalMessage();
        const text = modalCommentInput.value.trim();
        if (!text) { showModalMessage('Введите текст комментария', 'error'); return; }
        try {
            await addComment(currentTicketId, { author: currentUserName, text });
            modalCommentInput.value = '';
            await openTicketModal(currentTicketId);
        } catch (err) {
            showModalMessage('Ошибка: ' + err.message, 'error');
        }
    });

    // ========== ЗАГРУЗКА ==========
    async function loadAllTasks() {
        try {
            tasks = await searchTickets({});
            renderUserTasks();
            renderAdminTasks();
        } catch (err) {
            if (currentRole === 'admin') {
                if (adminTaskList) adminTaskList.innerHTML = `<div class="empty-state">Ошибка загрузки: ${escapeHtml(err.message)}</div>`;
            } else {
                if (userTaskList) userTaskList.innerHTML = `<div class="empty-state">Ошибка загрузки: ${escapeHtml(err.message)}</div>`;
            }
        }
    }

    // ========== ЭКРАНЫ ==========
    function updatePasswordFieldVisibility() {
        if (!adminOptionRadio || !passwordField) return;
        if (adminOptionRadio.checked) {
            passwordField.classList.add('visible');
        } else {
            passwordField.classList.remove('visible');
            if (passwordInput) { passwordInput.value = ''; passwordInput.type = 'password'; }
            if (togglePasswordBtn) togglePasswordBtn.textContent = '👁';
        }
    }
    function updateRoleSelectionStyle() {
        if (userOptionLabel) userOptionLabel.classList.remove('selected');
        if (adminOptionLabel) adminOptionLabel.classList.remove('selected');
        if (userOptionRadio && userOptionRadio.checked && userOptionLabel) userOptionLabel.classList.add('selected');
        if (adminOptionRadio && adminOptionRadio.checked && adminOptionLabel) adminOptionLabel.classList.add('selected');
    }
    function showScreen(screen) {
        if (loginScreen) loginScreen.style.display = 'none';
        if (userPanel) userPanel.classList.remove('active');
        if (adminPanel) adminPanel.classList.remove('active');
        if (screen === 'login') {
            if (loginScreen) loginScreen.style.display = '';
        } else if (screen === 'user') {
            if (userPanel) userPanel.classList.add('active');
        } else if (screen === 'admin') {
            if (adminPanel) adminPanel.classList.add('active');
        }
    }

    // ========== ВКЛАДКИ ==========
    if (userTabs) userTabs.addEventListener('click', function (e) {
        const btn = e.target.closest('.tab-btn');
        if (!btn) return;
        const tab = btn.getAttribute('data-tab');
        userTabs.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
        btn.classList.add('active');
        document.querySelectorAll('#userPanel .tab-pane').forEach(p => p.classList.remove('active'));
        const pane = $(tab === 'create' ? 'userTabCreate' : 'userTabList');
        if (pane) pane.classList.add('active');
    });

    // ========== ИНИЦИАЛИЗАЦИЯ ==========
    if (userOptionRadio) userOptionRadio.checked = true;
    if (adminOptionRadio) adminOptionRadio.checked = false;
    updateRoleSelectionStyle();
    updatePasswordFieldVisibility();
    clearGlobalMessage();
    showScreen('login');

    if (userOptionRadio) userOptionRadio.addEventListener('change', function () {
        if (this.checked) { updateRoleSelectionStyle(); updatePasswordFieldVisibility(); clearGlobalMessage(); }
    });
    if (adminOptionRadio) adminOptionRadio.addEventListener('change', function () {
        if (this.checked) { updateRoleSelectionStyle(); updatePasswordFieldVisibility(); clearGlobalMessage(); }
    });

    if (togglePasswordBtn) togglePasswordBtn.addEventListener('click', function () {
        if (!passwordInput) return;
        if (passwordInput.type === 'password') { passwordInput.type = 'text'; togglePasswordBtn.textContent = '🙈'; }
        else { passwordInput.type = 'password'; togglePasswordBtn.textContent = '👁'; }
    });
    if (userNameInput) userNameInput.addEventListener('keypress', function (e) {
        if (e.key === 'Enter') { e.preventDefault(); if (loginBtn) loginBtn.click(); }
    });
    if (passwordInput) passwordInput.addEventListener('keypress', function (e) {
        if (e.key === 'Enter') { e.preventDefault(); if (loginBtn) loginBtn.click(); }
    });

    if (loginBtn) loginBtn.addEventListener('click', function () {
        clearGlobalMessage();
        const enteredName = userNameInput ? userNameInput.value.trim() : '';
        if (!enteredName) {
            showGlobalMessage('Введите ваше имя', 'error');
            if (userNameInput) userNameInput.focus();
            return;
        }
        currentUserName = enteredName;
        if (adminOptionRadio && adminOptionRadio.checked) {
            const entered = passwordInput ? passwordInput.value.trim() : '';
            if (!entered) { showGlobalMessage('Введите пароль администратора', 'error'); if (passwordInput) passwordInput.focus(); return; }
            if (entered !== ADMIN_PASSWORD) { showGlobalMessage('Неверный пароль администратора', 'error'); if (passwordInput) { passwordInput.value = ''; passwordInput.focus(); } return; }
            currentRole = 'admin';
            showGlobalMessage('Вы вошли как администратор', 'success');
            setTimeout(async () => { clearGlobalMessage(); showScreen('admin'); await loadAllTasks(); }, 400);
        } else {
            currentRole = 'user';
            showGlobalMessage('Вы вошли как пользователь', 'success');
            setTimeout(async () => { clearGlobalMessage(); showScreen('user'); await loadAllTasks(); }, 400);
        }
    });

    // ========== СОЗДАНИЕ ЗАЯВКИ ==========
    let submitting = false;

    async function handleCreateTicket(e) {
        if (e && e.preventDefault) e.preventDefault();
        if (submitting) return;
        console.log('[helpdesk] handleCreateTicket called');

        if (!taskForm || !taskTitle || !taskDesc || !taskAudience) {
            console.error('[helpdesk] form elements missing');
            return;
        }

        const title = taskTitle.value.trim();
        const description = taskDesc.value.trim();
        const audience = taskAudience.value;

        if (!title || !description) {
            showCreateMessage('Заполните тему и описание', 'error');
            return;
        }
        if (!audience) {
            showCreateMessage('Введите аудиторию', 'error');
            taskAudience.focus();
            return;
}

        const payload = {
            title: title,
            description: description,
            priority: toBackendPriority(taskPriority ? taskPriority.value : 'Средний'),
            category: toBackendCategory(taskCategory ? taskCategory.value : 'Оборудование'),
            audience: audience,
            author: currentUserName
        };
        console.log('[helpdesk] sending payload', payload);

        const btn = createTicketBtn || taskForm.querySelector('button[type="submit"]');
        const origText = btn ? btn.textContent : 'Создать заявку';
        submitting = true;
        if (btn) { btn.disabled = true; btn.textContent = 'Отправка...'; }

        try {
            const created = await createTicket(payload);
            console.log('[helpdesk] created ticket:', created);
            taskForm.reset();
            if (taskPriority) taskPriority.value = 'Средний';
            if (taskCategory) taskCategory.value = 'Оборудование';
            if (taskAudience) taskAudience.value = '';
            await loadAllTasks();
            showCreateMessage('Заявка создана', 'success');
            setTimeout(() => clearCreateMessage(), 2500);
        } catch (err) {
            console.error('[helpdesk] create failed:', err);
            showCreateMessage('Не удалось создать заявку: ' + err.message, 'error');
        } finally {
            submitting = false;
            if (btn) { btn.disabled = false; btn.textContent = origText; }
        }
    }

    if (taskForm) {
        taskForm.addEventListener('submit', handleCreateTicket);
    }
    if (createTicketBtn) {
        // Дублируем обработчик на click — на случай, если submit не сработает из-за валидации
        createTicketBtn.addEventListener('click', function (e) {
            // Если форма не отправилась (например, браузер заблокировал submit), вызываем вручную
            if (e.defaultPrevented) return;
            // Не мешаем нативному submit, но подстрахуемся: preventDefault + ручной вызов
            e.preventDefault();
            handleCreateTicket();
        });
    }

    // ========== ФИЛЬТРЫ ==========
    if (userSearchInput) userSearchInput.addEventListener('input', renderUserTasks);
    if (userStatusFilter) userStatusFilter.addEventListener('change', renderUserTasks);

    if (adminSearchInput) adminSearchInput.addEventListener('input', renderAdminTasks);
    if (adminStatusFilter) adminStatusFilter.addEventListener('change', renderAdminTasks);
    if (adminCategoryFilter) adminCategoryFilter.addEventListener('change', renderAdminTasks);
    if (adminPriorityFilter) adminPriorityFilter.addEventListener('change', renderAdminTasks);
    if (adminAudienceFilter) adminAudienceFilter.addEventListener('change', renderAdminTasks);

    if (adminRefreshBtn) adminRefreshBtn.addEventListener('click', async function () {
        const orig = this.textContent;
        this.disabled = true;
        this.textContent = 'Загрузка...';
        await loadAllTasks();
        this.textContent = orig;
        this.disabled = false;
    });

    // ========== ВЫХОД ==========
    function logout() {
        showScreen('login');
        clearGlobalMessage();
        if (passwordInput) { passwordInput.value = ''; passwordInput.type = 'password'; }
        if (togglePasswordBtn) togglePasswordBtn.textContent = '👁';
        if (userOptionRadio) userOptionRadio.checked = true;
        if (adminOptionRadio) adminOptionRadio.checked = false;
        updateRoleSelectionStyle();
        updatePasswordFieldVisibility();
        currentRole = 'user';
        currentTicketId = null;
        currentUserName = '';
        if (userNameInput) userNameInput.value = '';
    }
    if (userLogoutBtn) userLogoutBtn.addEventListener('click', logout);
    if (adminLogoutBtn) adminLogoutBtn.addEventListener('click', logout);

    // ========== СТАРТ ==========
    bindTaskClickHandlers();

    console.log('[helpdesk] script initialized');
})();
