// Global state
let currentUser = null;
let currentCard = null;
let products = [];

// API Base URL
const API_BASE_URL = 'http://localhost:8080';

// Initialize the application
document.addEventListener('DOMContentLoaded', function() {
    loadProducts();
    setupEventListeners();
});

// Event Listeners
function setupEventListeners() {
    // Card Authentication
    document.getElementById('card-auth-form').addEventListener('submit', handleCardAuth);
    
    // Card Registration
    document.getElementById('card-registration-form').addEventListener('submit', handleCardRegistration);
    
    // Operations
    document.getElementById('withdraw-form').addEventListener('submit', handleWithdraw);
    document.getElementById('deposit-form').addEventListener('submit', handleDeposit);
    document.getElementById('transfer-form').addEventListener('submit', handleTransfer);
    
    // Input formatting
    document.getElementById('card-number').addEventListener('input', formatCardNumber);
    document.getElementById('phone-number').addEventListener('input', formatPhoneNumber);
}

// Screen Navigation
function showScreen(screenId) {
    document.querySelectorAll('.screen').forEach(screen => {
        screen.classList.remove('active');
    });
    document.getElementById(screenId).classList.add('active');
}

function showWelcome() {
    showScreen('welcome-screen');
    currentUser = null;
    currentCard = null;
}

function showCardAuth() {
    showScreen('card-auth-screen');
}

function showMainMenu() {
    showScreen('main-menu-screen');
    if (currentUser) {
        loadAccountBalance();
    }
}

function showCardRegistration() {
    showScreen('card-registration-screen');
}

function showShop() {
    showScreen('shop-screen');
    loadProducts();
}

function showWithdraw() {
    showScreen('withdraw-screen');
}

function showDeposit() {
    showScreen('deposit-screen');
}

function showTransfer() {
    showScreen('transfer-screen');
}

// Card Authentication
async function handleCardAuth(e) {
    e.preventDefault();
    
    const cardNumber = document.getElementById('card-number').value.replace(/\s/g, '');
    const pinCode = document.getElementById('pin-code').value;
    
    if (!cardNumber || !pinCode) {
        showNotification('Пожалуйста, заполните все поля', 'error');
        return;
    }
    
    showLoading(true);
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/cards/auth`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                cardNumber: cardNumber,
                pinCode: pinCode
            })
        });
        
        const data = await response.json();
        
        if (response.ok) {
            currentCard = data;
            currentUser = {
                cardNumber: cardNumber,
                accountNumber: data.accountNumber
            };
            
            document.getElementById('user-card-number').textContent = `Карта: ${formatCardNumberDisplay(cardNumber)}`;
            showMainMenu();
            showNotification('Успешная аутентификация!', 'success');
        } else {
            showNotification(data.message || 'Ошибка аутентификации', 'error');
        }
    } catch (error) {
        console.error('Auth error:', error);
        showNotification('Ошибка соединения с сервером', 'error');
    } finally {
        showLoading(false);
    }
}

// Card Registration
async function handleCardRegistration(e) {
    e.preventDefault();
    
    const fullName = document.getElementById('full-name').value;
    const phoneNumber = document.getElementById('phone-number').value;
    const accountType = document.getElementById('account-type').value;
    const initialBalance = parseFloat(document.getElementById('initial-balance').value);
    
    if (!fullName || !phoneNumber || !accountType || initialBalance < 0) {
        showNotification('Пожалуйста, заполните все поля корректно', 'error');
        return;
    }
    
    showLoading(true);
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/accounts`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                fullName: fullName,
                phoneNumber: phoneNumber,
                accountType: accountType,
                initialBalance: initialBalance
            })
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showNotification(`Карта успешно зарегистрирована! Номер карты: ${data.cardNumber}, PIN: ${data.pinCode}`, 'success');
            document.getElementById('card-registration-form').reset();
            setTimeout(() => showWelcome(), 3000);
        } else {
            showNotification(data.message || 'Ошибка регистрации', 'error');
        }
    } catch (error) {
        console.error('Registration error:', error);
        showNotification('Ошибка соединения с сервером', 'error');
    } finally {
        showLoading(false);
    }
}

// Account Operations
async function loadAccountBalance() {
    if (!currentUser) return;
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/accounts/${currentUser.accountNumber}`);
        const data = await response.json();
        
        if (response.ok) {
            document.getElementById('account-balance').textContent = `${data.balance.toLocaleString()} ₽`;
        }
    } catch (error) {
        console.error('Balance load error:', error);
    }
}

async function checkBalance() {
    await loadAccountBalance();
    showNotification('Баланс обновлен', 'success');
}

async function handleWithdraw(e) {
    e.preventDefault();
    
    const amount = parseFloat(document.getElementById('withdraw-amount').value);
    
    if (!amount || amount <= 0) {
        showNotification('Введите корректную сумму', 'error');
        return;
    }
    
    showLoading(true);
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/transactions/withdraw`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                accountNumber: currentUser.accountNumber,
                amount: amount
            })
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showNotification(`Успешно снято ${amount.toLocaleString()} ₽`, 'success');
            document.getElementById('withdraw-form').reset();
            loadAccountBalance();
            setTimeout(() => showMainMenu(), 2000);
        } else {
            showNotification(data.message || 'Ошибка снятия средств', 'error');
        }
    } catch (error) {
        console.error('Withdraw error:', error);
        showNotification('Ошибка соединения с сервером', 'error');
    } finally {
        showLoading(false);
    }
}

async function handleDeposit(e) {
    e.preventDefault();
    
    const amount = parseFloat(document.getElementById('deposit-amount').value);
    
    if (!amount || amount <= 0) {
        showNotification('Введите корректную сумму', 'error');
        return;
    }
    
    showLoading(true);
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/transactions/deposit`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                accountNumber: currentUser.accountNumber,
                amount: amount
            })
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showNotification(`Успешно пополнено на ${amount.toLocaleString()} ₽`, 'success');
            document.getElementById('deposit-form').reset();
            loadAccountBalance();
            setTimeout(() => showMainMenu(), 2000);
        } else {
            showNotification(data.message || 'Ошибка пополнения', 'error');
        }
    } catch (error) {
        console.error('Deposit error:', error);
        showNotification('Ошибка соединения с сервером', 'error');
    } finally {
        showLoading(false);
    }
}

async function handleTransfer(e) {
    e.preventDefault();
    
    const targetAccount = document.getElementById('transfer-account').value;
    const amount = parseFloat(document.getElementById('transfer-amount').value);
    
    if (!targetAccount || !amount || amount <= 0) {
        showNotification('Заполните все поля корректно', 'error');
        return;
    }
    
    showLoading(true);
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/transactions/transfer`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                fromAccountNumber: currentUser.accountNumber,
                toAccountNumber: targetAccount,
                amount: amount
            })
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showNotification(`Успешно переведено ${amount.toLocaleString()} ₽`, 'success');
            document.getElementById('transfer-form').reset();
            loadAccountBalance();
            setTimeout(() => showMainMenu(), 2000);
        } else {
            showNotification(data.message || 'Ошибка перевода', 'error');
        }
    } catch (error) {
        console.error('Transfer error:', error);
        showNotification('Ошибка соединения с сервером', 'error');
    } finally {
        showLoading(false);
    }
}

// Shop Functions
async function loadProducts() {
    try {
        const response = await fetch(`${API_BASE_URL}/api/products`);
        const data = await response.json();
        
        if (response.ok) {
            products = data;
            renderProducts();
        }
    } catch (error) {
        console.error('Products load error:', error);
    }
}

function renderProducts() {
    const productsGrid = document.getElementById('products-grid');
    productsGrid.innerHTML = '';
    
    products.forEach(product => {
        const productCard = document.createElement('div');
        productCard.className = 'product-card';
        productCard.onclick = () => purchaseProduct(product);
        
        productCard.innerHTML = `
            <div class="product-icon">
                <i class="fas fa-${getProductIcon(product.name)}"></i>
            </div>
            <div class="product-name">${product.name}</div>
            <div class="product-price">${product.price.toLocaleString()} ₽</div>
        `;
        
        productsGrid.appendChild(productCard);
    });
}

function getProductIcon(productName) {
    const name = productName.toLowerCase();
    if (name.includes('сигарет')) return 'smoking-ban';
    if (name.includes('кофе')) return 'coffee';
    if (name.includes('чай')) return 'coffee';
    if (name.includes('вода')) return 'tint';
    if (name.includes('сок')) return 'tint';
    if (name.includes('хлеб')) return 'bread-slice';
    if (name.includes('молоко')) return 'wine-bottle';
    return 'shopping-bag';
}

async function purchaseProduct(product) {
    if (!currentUser) {
        showNotification('Необходимо войти в систему', 'error');
        return;
    }
    
    if (!confirm(`Купить "${product.name}" за ${product.price.toLocaleString()} ₽?`)) {
        return;
    }
    
    showLoading(true);
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/purchases`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                accountNumber: currentUser.accountNumber,
                productId: product.id,
                quantity: 1
            })
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showNotification(`Успешно куплено: ${product.name}`, 'success');
            loadAccountBalance();
        } else {
            showNotification(data.message || 'Ошибка покупки', 'error');
        }
    } catch (error) {
        console.error('Purchase error:', error);
        showNotification('Ошибка соединения с сервером', 'error');
    } finally {
        showLoading(false);
    }
}

// Utility Functions
function formatCardNumber(e) {
    let value = e.target.value.replace(/\s/g, '');
    let formattedValue = value.replace(/(.{4})/g, '$1 ').trim();
    e.target.value = formattedValue;
}

function formatPhoneNumber(e) {
    let value = e.target.value.replace(/\D/g, '');
    if (value.startsWith('8')) {
        value = '7' + value.slice(1);
    }
    if (value.startsWith('7')) {
        let formatted = '+7';
        if (value.length > 1) {
            formatted += ' (' + value.slice(1, 4);
        }
        if (value.length >= 4) {
            formatted += ') ' + value.slice(4, 7);
        }
        if (value.length >= 7) {
            formatted += '-' + value.slice(7, 9);
        }
        if (value.length >= 9) {
            formatted += '-' + value.slice(9, 11);
        }
        e.target.value = formatted;
    }
}

function formatCardNumberDisplay(cardNumber) {
    return cardNumber.replace(/(.{4})/g, '$1 ').trim();
}

function setAmount(amount) {
    const amountInput = document.getElementById('withdraw-amount');
    if (amountInput) {
        amountInput.value = amount;
    }
}

function logout() {
    currentUser = null;
    currentCard = null;
    showWelcome();
    showNotification('Вы вышли из системы', 'success');
}

function showHelp() {
    alert(`Flux Банк Терминал - Инструкция:

1. Вставьте карту и введите PIN код для входа
2. Или зарегистрируйте новую карту
3. Выберите нужную операцию:
   - Проверить баланс
   - Снять наличные
   - Пополнить счет
   - Перевести деньги
   - Покупки в магазине

Для демонстрации используйте:
- Номер карты: 0001759630275319
- PIN код: 1234`);
}

// UI Functions
function showLoading(show) {
    const overlay = document.getElementById('loading-overlay');
    if (show) {
        overlay.classList.add('active');
    } else {
        overlay.classList.remove('active');
    }
}

function showNotification(message, type = 'success') {
    const notification = document.getElementById('notification');
    const messageEl = notification.querySelector('.notification-message');
    const iconEl = notification.querySelector('.notification-icon');
    
    messageEl.textContent = message;
    
    // Remove existing classes
    notification.classList.remove('success', 'error');
    
    // Add new class and icon
    notification.classList.add(type);
    if (type === 'success') {
        iconEl.className = 'notification-icon fas fa-check-circle';
    } else {
        iconEl.className = 'notification-icon fas fa-exclamation-circle';
    }
    
    notification.classList.add('show');
    
    setTimeout(() => {
        notification.classList.remove('show');
    }, 4000);
}

// Keyboard shortcuts
document.addEventListener('keydown', function(e) {
    if (e.key === 'Escape') {
        if (currentUser) {
            showMainMenu();
        } else {
            showWelcome();
        }
    }
});
