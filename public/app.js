const button = document.getElementById('createUserButton');
const resultBox = document.getElementById('resultBox');

const counterBtn = document.getElementById('counterBtn');
const logoutBtn = document.getElementById('logoutBtn');
const sessionBox = document.getElementById('sessionBox');

// POST /api/users
button.addEventListener('click', async () => {
    const name = document.getElementById('nameInput').value;
    const email = document.getElementById('emailInput').value;

    try {
        const response = await fetch('/api/users', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json; charset=UTF-8'
            },
            body: JSON.stringify({ name, email })
        });

        const text = await response.text();
        resultBox.textContent = `HTTP ${response.status}\n${text}`;
    } catch (error) {
        resultBox.textContent = 'Ошибка: ' + error;
    }
});

// GET /counter (сессия)
counterBtn.addEventListener('click', async () => {
    const response = await fetch('/counter');
    sessionBox.textContent = await response.text();
});

// GET /logout
logoutBtn.addEventListener('click', async () => {
    const response = await fetch('/logout');
    sessionBox.textContent = await response.text();
});
