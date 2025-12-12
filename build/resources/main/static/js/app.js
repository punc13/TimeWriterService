// app.js - Основные функции приложения

// Инициализация приложения
document.addEventListener('DOMContentLoaded', function() {
    initTooltips();
    initStatusColors();
    initEventListeners();
});

// Инициализация тултипов
function initTooltips() {
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function(tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });
}

// Инициализация цветов статусов
function initStatusColors() {
    const statusElements = document.querySelectorAll('.status-badge');
    statusElements.forEach(el => {
        const status = el.textContent.trim().toUpperCase().replace(/ /g, '_');
        el.classList.add(`status-${status}`);
    });
}

// Инициализация обработчиков событий
function initEventListeners() {
    // Поиск по таблице
    const searchInput = document.querySelector('.search-box input');
    if (searchInput) {
        searchInput.addEventListener('input', function(e) {
            const searchTerm = e.target.value.toLowerCase();
            const rows = document.querySelectorAll('#applicationsTable tbody tr');

            rows.forEach(row => {
                const text = row.textContent.toLowerCase();
                row.style.display = text.includes(searchTerm) ? '' : 'none';
            });
        });
    }

    // Фильтрация по статусам
    document.querySelectorAll('.filter-tags .badge').forEach(badge => {
        badge.addEventListener('click', function() {
            const filter = this.textContent.split(' ')[0];
            filterTableByStatus(filter);
        });
    });
}

// Фильтрация таблицы по статусу
function filterTableByStatus(statusFilter) {
    const rows = document.querySelectorAll('#applicationsTable tbody tr');
    let visibleCount = 0;

    rows.forEach(row => {
        const statusBadge = row.querySelector('.status-badge');
        if (statusBadge) {
            const statusText = statusBadge.textContent.toUpperCase();
            const shouldShow = statusFilter === 'Все' || statusText.includes(statusFilter.toUpperCase());
            row.style.display = shouldShow ? '' : 'none';
            if (shouldShow) visibleCount++;
        }
    });

    // Обновляем счетчик
    const counter = document.querySelector('.pagination .text-muted');
    if (counter) {
        counter.textContent = `Показано ${visibleCount} из ${rows.length} заявок`;
    }
}

// Экспорт данных в CSV
function exportToCSV() {
    const rows = document.querySelectorAll('#applicationsTable tbody tr');
    let csv = '№ Заявки;Клиент;Техника;Сумма;Аванс;Статус;Срок;Менеджер\n';

    rows.forEach(row => {
        if (row.style.display !== 'none') {
            const cells = row.querySelectorAll('td');
            const rowData = Array.from(cells).map(cell => {
                // Убираем HTML и экранируем точку с запятой
                let text = cell.textContent.replace(/\n/g, ' ').trim();
                return `"${text.replace(/"/g, '""')}"`;
            }).slice(0, 8); // Берем первые 8 колонок
            csv += rowData.join(';') + '\n';
        }
    });

    // Создаем и скачиваем файл
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    link.setAttribute('href', url);
    link.setAttribute('download', `заявки_${new Date().toLocaleDateString('ru-RU')}.csv`);
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
}

// Быстрое изменение статуса
function quickChangeStatus(appId, newStatus) {
    const statusMap = {
        'NEW': 'Новая',
        'PROCESSING': 'В обработке',
        'APPROVED': 'Одобрена',
        'REJECTED': 'Отклонена',
        'SIGNED': 'Договор подписан'
    };

    // Находим строку в таблице
    const row = document.querySelector(`tr[onclick*="id=${appId}"]`);
    if (row) {
        const statusCell = row.querySelector('.status-badge');
        if (statusCell) {
            statusCell.textContent = statusMap[newStatus] || newStatus;
            statusCell.className = `status-badge status-${newStatus}`;

            // Показываем уведомление
            showToast('Статус успешно обновлен!', 'success');
        }
    }
}

// Показ toast уведомлений
function showToast(message, type = 'info') {
    // Создаем контейнер для toast если его нет
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        container.style.cssText = 'position: fixed; top: 20px; right: 20px; z-index: 1050;';
        document.body.appendChild(container);
    }

    // Создаем toast
    const toastId = 'toast-' + Date.now();
    const toast = document.createElement('div');
    toast.id = toastId;
    toast.className = `toast align-items-center text-bg-${type} border-0`;
    toast.setAttribute('role', 'alert');
    toast.innerHTML = `
        <div class="d-flex">
            <div class="toast-body">
                ${message}
            </div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
        </div>
    `;

    container.appendChild(toast);

    // Инициализируем и показываем toast
    const bsToast = new bootstrap.Toast(toast, { delay: 3000 });
    bsToast.show();

    // Удаляем toast после скрытия
    toast.addEventListener('hidden.bs.toast', function() {
        toast.remove();
    });
}

// Функция для имитации загрузки данных
function simulateLoading() {
    const table = document.getElementById('applicationsTable');
    const tableBody = table.querySelector('tbody');

    // Показываем индикатор загрузки
    tableBody.innerHTML = `
        <tr>
            <td colspan="9" class="text-center py-5">
                <div class="spinner-border text-primary" role="status">
                    <span class="visually-hidden">Загрузка...</span>
                </div>
                <p class="mt-3 text-muted">Загрузка данных...</p>
            </td>
        </tr>
    `;

    // Имитация задержки
    setTimeout(() => {
        // Возвращаем данные
        window.location.reload();
    }, 1000);
}

// Автоматическое обновление данных
let autoRefreshInterval;
function startAutoRefresh(interval = 60000) { // 60 секунд
    autoRefreshInterval = setInterval(() => {
        const badge = document.querySelector('.navbar .badge');
        if (badge) {
            const current = parseInt(badge.textContent);
            badge.textContent = current + Math.floor(Math.random() * 3);
        }
    }, interval);
}

function stopAutoRefresh() {
    if (autoRefreshInterval) {
        clearInterval(autoRefreshInterval);
    }
}

// Инициализация при загрузке страницы
startAutoRefresh();

// Обработка перед закрытием страницы
window.addEventListener('beforeunload', stopAutoRefresh);