const apiBase = '/api';
let currentEntity = 'students';

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('entity-select').addEventListener('change', (e) => {
        currentEntity = e.target.value;
        renderToolbar(currentEntity);
        fetchList();
    });

    document.getElementById('btn-failing').addEventListener('click', fetchFailingGrades);
    document.getElementById('btn-workload').addEventListener('click', fetchTeacherWorkload);
    document.getElementById('btn-averages').addEventListener('click', fetchDisciplineAverages);

    renderToolbar(currentEntity);
    fetchList();
});

function renderToolbar(entity) {
    const toolbar = document.getElementById('toolbar');
    toolbar.innerHTML = '';

    addButton(toolbar, '📋 Список', fetchList);
    addButton(toolbar, '➕ Создать', () => showCreate());

    const idInput = document.createElement('input');
    idInput.id = 'entity-id';
    idInput.placeholder = 'ID';
    idInput.type = 'number';
    toolbar.appendChild(idInput);
    addButton(toolbar, '🔍 Найти по ID', () => getById());

    if (entity === 'students') {
        const groupInput = document.createElement('input');
        groupInput.id = 'search-group';
        groupInput.placeholder = 'Номер группы';
        toolbar.appendChild(groupInput);
        addButton(toolbar, 'Поиск по группе', () => searchByGroup());
    } else if (entity === 'disciplines') {
        const nameInput = document.createElement('input');
        nameInput.id = 'search-name';
        nameInput.placeholder = 'Название дисциплины';
        toolbar.appendChild(nameInput);
        addButton(toolbar, 'Поиск по названию', () => searchByName());
    } else if (entity === 'teachers') {
        const deptInput = document.createElement('input');
        deptInput.id = 'search-dept';
        deptInput.placeholder = 'Кафедра';
        toolbar.appendChild(deptInput);
        addButton(toolbar, 'Поиск по кафедре', () => searchByDepartment());
    } else if (entity === 'grades') {
        const studentInput = document.createElement('input');
        studentInput.id = 'search-student';
        studentInput.placeholder = 'ID студента';
        studentInput.type = 'number';
        toolbar.appendChild(studentInput);
        addButton(toolbar, 'По студенту', () => searchByStudent());

        const discInput = document.createElement('input');
        discInput.id = 'search-discipline';
        discInput.placeholder = 'ID дисциплины';
        discInput.type = 'number';
        toolbar.appendChild(discInput);
        addButton(toolbar, 'По дисциплине', () => searchByDiscipline());
    }
}

function addButton(parent, text, clickHandler) {
    const btn = document.createElement('button');
    btn.textContent = text;
    btn.onclick = clickHandler;
    parent.appendChild(btn);
}

function buildTable(data) {
    const container = document.getElementById('table-container');
    container.innerHTML = '';
    if (!Array.isArray(data) || data.length === 0) {
        container.innerHTML = '<i>Нет данных</i>';
        return;
    }
    const table = document.createElement('table');
    const thead = document.createElement('thead');
    const headerRow = document.createElement('tr');

    const keys = Array.from(data.reduce((set, obj) => {
        Object.keys(obj).forEach(k => set.add(k));
        return set;
    }, new Set()));

    keys.forEach(k => {
        const th = document.createElement('th');
        th.textContent = k;
        headerRow.appendChild(th);
    });

    if (data.length > 0 && data[0].hasOwnProperty('id') && !data[0].hasOwnProperty('discipline_name')) {
        const thAction = document.createElement('th');
        thAction.textContent = 'Действия';
        headerRow.appendChild(thAction);
    }
    thead.appendChild(headerRow);
    table.appendChild(thead);

    const tbody = document.createElement('tbody');
    data.forEach(obj => {
        const tr = document.createElement('tr');
        keys.forEach(k => {
            const td = document.createElement('td');
            td.textContent = obj[k] ?? '';
            tr.appendChild(td);
        });
        if (obj.hasOwnProperty('id') && !obj.hasOwnProperty('discipline_name')) {
            const tdAction = document.createElement('td');
            const btnEdit = document.createElement('button');
            btnEdit.textContent = '✏️ Изменить';
            btnEdit.onclick = () => showEdit(obj);
            const btnDel = document.createElement('button');
            btnDel.textContent = '❌ Удалить';
            btnDel.onclick = () => { if (confirm('Удалить запись?')) del(obj); };
            tdAction.appendChild(btnEdit);
            tdAction.appendChild(btnDel);
            tr.appendChild(tdAction);
        }
        tbody.appendChild(tr);
    });
    table.appendChild(tbody);
    container.appendChild(table);
}

function fetchList() {
    fetch(`${apiBase}/${currentEntity}`)
        .then(r => r.json())
        .then(data => buildTable(data))
        .catch(console.error);
}

function getById() {
    const id = document.getElementById('entity-id').value;
    if (!id) return alert('Введите ID');
    fetch(`${apiBase}/${currentEntity}/${id}`)
        .then(r => {
            if (!r.ok) throw new Error('Не найдено');
            return r.json();
        })
        .then(data => buildTable([data]))
        .catch(err => alert(err));
}

function showCreate() {
    const formDiv = document.getElementById('form');
    formDiv.innerHTML = '';
    const form = document.createElement('div');

    let html = '';
    if (currentEntity === 'students') {
        html = '<input id="fio" placeholder="ФИО"> ' +
               '<input id="groupName" placeholder="Группа">';
    } else if (currentEntity === 'disciplines') {
        html = '<input id="name" placeholder="Название"> ' +
               '<input id="description" placeholder="Описание">';
    } else if (currentEntity === 'teachers') {
        html = '<input id="fio" placeholder="ФИО"> ' +
               '<input id="department" placeholder="Кафедра">';
    } else if (currentEntity === 'grades') {
        html = '<input id="studentId" placeholder="ID студента" type="number"> ' +
               '<input id="disciplineId" placeholder="ID дисциплины" type="number"> ' +
               '<input id="teacherId" placeholder="ID преподавателя" type="number"> ' +
               '<input id="grade" placeholder="Оценка (2-5)" type="number" min="2" max="5"> ' +
               '<input id="date" placeholder="Дата (ГГГГ-ММ-ДД)">';
    }

    form.innerHTML = html + '<button id="save">Сохранить</button>';
    formDiv.appendChild(form);

    document.getElementById('save').onclick = () => {
        const data = {};
        form.querySelectorAll('input').forEach(inp => {
            if (inp.value === '') return;
            let val = inp.value;
            if (inp.type === 'number') val = Number(val);
            data[inp.id] = val;
        });
        fetch(`${apiBase}/${currentEntity}`, {
            method: 'POST',
            headers: { 'content-type': 'application/json' },
            body: JSON.stringify(data)
        })
            .then(r => {
                if (!r.ok) return r.text().then(msg => { throw new Error(msg); });
                return r.json();
            })
            .then(res => { fetchList(); formDiv.innerHTML = ''; })
            .catch(err => alert('Ошибка: ' + err.message));
    };
}

function showEdit(obj) {
    const formDiv = document.getElementById('form');
    formDiv.innerHTML = '';
    const form = document.createElement('div');

    let html = '';
    for (const key in obj) {
        if (key === 'id') continue;
        let inputAttrs = `id="${key}" value="${obj[key]}" placeholder="${key}"`;
        if (key === 'grade') {
            inputAttrs += ' type="number" min="2" max="5"';
        } else if (typeof obj[key] === 'number') {
            inputAttrs += ' type="number"';
        }
        html += `<input ${inputAttrs}> `;
    }
    form.innerHTML = html + '<button id="update">Обновить</button>';
    formDiv.appendChild(form);

    document.getElementById('update').onclick = () => {
        const data = {};
        form.querySelectorAll('input').forEach(inp => {
            if (inp.value === '') return;
            let val = inp.value;
            if (inp.type === 'number') val = Number(val);
            data[inp.id] = val;
        });
        fetch(`${apiBase}/${currentEntity}/${obj.id}`, {
            method: 'PUT',
            headers: { 'content-type': 'application/json' },
            body: JSON.stringify(data)
        })
            .then(r => {
                if (!r.ok) return r.text().then(msg => { throw new Error(msg); });
                return r.json();
            })
            .then(res => { fetchList(); formDiv.innerHTML = ''; })
            .catch(err => alert('Ошибка: ' + err.message));
    };
}

function del(obj) {
    fetch(`${apiBase}/${currentEntity}/${obj.id}`, { method: 'DELETE' })
        .then(r => {
            if (!r.ok) throw new Error('Ошибка удаления');
            fetchList();
        })
        .catch(err => alert(err.message));
}

function searchByGroup() {
    const group = document.getElementById('search-group').value;
    if (!group) return alert('Введите группу');
    fetch(`${apiBase}/students/bygroup?group=${encodeURIComponent(group)}`)
        .then(r => r.json())
        .then(data => buildTable(data))
        .catch(console.error);
}

function searchByName() {
    const name = document.getElementById('search-name').value;
    if (!name) return alert('Введите название дисциплины');
    fetch(`${apiBase}/disciplines/byname?name=${encodeURIComponent(name)}`)
        .then(r => r.json())
        .then(data => buildTable(data))
        .catch(console.error);
}

function searchByDepartment() {
    const dept = document.getElementById('search-dept').value;
    if (!dept) return alert('Введите кафедру');
    fetch(`${apiBase}/teachers/bydepartment?dept=${encodeURIComponent(dept)}`)
        .then(r => r.json())
        .then(data => buildTable(data))
        .catch(console.error);
}

function searchByStudent() {
    const id = document.getElementById('search-student').value;
    if (!id) return alert('Введите ID студента');
    fetch(`${apiBase}/grades/bystudent/${id}`)
        .then(r => r.json())
        .then(data => buildTable(data))
        .catch(console.error);
}

function searchByDiscipline() {
    const id = document.getElementById('search-discipline').value;
    if (!id) return alert('Введите ID дисциплины');
    fetch(`${apiBase}/grades/bydiscipline/${id}`)
        .then(r => r.json())
        .then(data => buildTable(data))
        .catch(console.error);
}

function fetchFailingGrades() {
    fetch(`${apiBase}/reports/failing-grades`)
        .then(r => r.json())
        .then(data => buildTable(data))
        .catch(console.error);
}

function fetchTeacherWorkload() {
    fetch(`${apiBase}/reports/teacher-workload`)
        .then(r => r.json())
        .then(data => buildTable(data))
        .catch(console.error);
}

function fetchDisciplineAverages() {
    fetch(`${apiBase}/reports/discipline-averages`)
        .then(r => r.json())
        .then(data => buildTable(data))
        .catch(console.error);
}