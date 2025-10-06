package com.banking.terminal.controller;

import com.banking.terminal.service.TerminalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.Console;

@RestController
@Component
public class TerminalController implements CommandLineRunner {

    private final TerminalService terminalService;

    @Autowired
    public TerminalController(TerminalService terminalService) {
        this.terminalService = terminalService;
    }

    @Override
    public void run(String... args) throws Exception {
        // Проверяем, есть ли интерактивный ввод
        Console console = System.console();
        if (console != null) {
            // Есть интерактивный ввод - запускаем терминал
            terminalService.startTerminal();
        } else {
            // Нет интерактивного ввода - просто запускаем веб-сервер
            System.out.println("🚀 Flux Банк Терминал запущен в веб-режиме!");
            System.out.println("📱 Откройте браузер и перейдите по адресу: http://localhost:8084");
            System.out.println("💳 Для демонстрации используйте карту: 0001759630275319, PIN: 1234");
        }
    }

    @GetMapping(value = "/", produces = "text/html")
    public String home() {
        return """
            <!DOCTYPE html>
            <html lang="ru">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Flux Банк Терминал</title>
                <style>
                    * {
                        margin: 0;
                        padding: 0;
                        box-sizing: border-box;
                    }
                    
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                        min-height: 100vh;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        color: white;
                    }
                    
                    .container {
                        text-align: center;
                        max-width: 500px;
                        padding: 2rem;
                        background: rgba(255, 255, 255, 0.1);
                        border-radius: 20px;
                        backdrop-filter: blur(10px);
                        box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
                    }
                    
                    .logo {
                        font-size: 3rem;
                        margin-bottom: 1rem;
                        text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
                    }
                    
                    .title {
                        font-size: 2rem;
                        margin-bottom: 2rem;
                        font-weight: 300;
                    }
                    
                    .buttons {
                        display: flex;
                        flex-direction: column;
                        gap: 1rem;
                    }
                    
                    .btn {
                        padding: 1rem 2rem;
                        font-size: 1.1rem;
                        border: none;
                        border-radius: 10px;
                        background: rgba(255, 255, 255, 0.2);
                        color: white;
                        cursor: pointer;
                        transition: all 0.3s ease;
                        backdrop-filter: blur(5px);
                        font-weight: bold;
                        text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.5);
                    }
                    
                    .btn:hover {
                        background: rgba(255, 255, 255, 0.4);
                        transform: translateY(-2px);
                        box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
                        color: white;
                        text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.7);
                    }
                    
                    .demo-info {
                        margin-top: 2rem;
                        padding: 1rem;
                        background: rgba(255, 255, 255, 0.1);
                        border-radius: 10px;
                        font-size: 0.9rem;
                    }
                    
                    /* Модальные окна */
                    .modal {
                        display: none;
                        position: fixed;
                        z-index: 1000;
                        left: 0;
                        top: 0;
                        width: 100%;
                        height: 100%;
                        background-color: rgba(0, 0, 0, 0.5);
                        backdrop-filter: blur(5px);
                    }
                    
                    .modal-content {
                        background: rgba(255, 255, 255, 0.95);
                        margin: 5% auto;
                        padding: 2rem;
                        border-radius: 20px;
                        width: 90%;
                        max-width: 500px;
                        color: #333;
                        box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
                    }
                    
                    .close {
                        color: #aaa;
                        float: right;
                        font-size: 28px;
                        font-weight: bold;
                        cursor: pointer;
                    }
                    
                    .close:hover {
                        color: #000;
                    }
                    
                    .form-group {
                        margin-bottom: 1rem;
                        text-align: left;
                    }
                    
                    .form-group label {
                        display: block;
                        margin-bottom: 0.5rem;
                        font-weight: bold;
                        color: #333;
                    }
                    
                    .form-group input, .form-group select {
                        width: 100%;
                        padding: 0.75rem;
                        border: 2px solid #ddd;
                        border-radius: 10px;
                        font-size: 1rem;
                        transition: border-color 0.3s ease;
                    }
                    
                    .form-group input:focus, .form-group select:focus {
                        outline: none;
                        border-color: #667eea;
                    }
                    
                    .btn-primary {
                        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                        color: white;
                        border: none;
                        padding: 1rem 2rem;
                        border-radius: 10px;
                        font-size: 1rem;
                        cursor: pointer;
                        transition: all 0.3s ease;
                        width: 100%;
                        margin-top: 1rem;
                    }
                    
                    .btn-primary:hover {
                        transform: translateY(-2px);
                        box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
                    }
                    
                    .btn-secondary {
                        background: #6c757d;
                        color: white;
                        border: none;
                        padding: 0.5rem 1rem;
                        border-radius: 5px;
                        cursor: pointer;
                        margin-right: 0.5rem;
                    }
                    
                    .alert {
                        padding: 1rem;
                        border-radius: 10px;
                        margin-bottom: 1rem;
                    }
                    
                    .alert-success {
                        background-color: #d4edda;
                        color: #155724;
                        border: 1px solid #c3e6cb;
                    }
                    
                    .alert-error {
                        background-color: #f8d7da;
                        color: #721c24;
                        border: 1px solid #f5c6cb;
                    }
                    
                    .balance-display {
                        background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
                        color: white;
                        padding: 1rem;
                        border-radius: 10px;
                        margin-bottom: 1rem;
                        font-size: 1.2rem;
                        font-weight: bold;
                    }
                    
                    .products-grid {
                        display: grid;
                        grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
                        gap: 1rem;
                        margin-top: 1rem;
                    }
                    
                    .product-card {
                        background: #f8f9fa;
                        border: 2px solid #e9ecef;
                        border-radius: 10px;
                        padding: 1rem;
                        text-align: center;
                        transition: all 0.3s ease;
                    }
                    
                    .product-card:hover {
                        border-color: #667eea;
                        transform: translateY(-2px);
                        box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
                    }
                    
                    .product-name {
                        font-weight: bold;
                        color: #333;
                        margin-bottom: 0.5rem;
                    }
                    
                    .product-price {
                        color: #28a745;
                        font-size: 1.2rem;
                        font-weight: bold;
                    }
                    
                    /* Информация о пользователе */
                    .user-info {
                        margin-bottom: 2rem;
                    }
                    
                    .user-card {
                        background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
                        color: white;
                        padding: 1.5rem;
                        border-radius: 15px;
                        text-align: left;
                        box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
                    }
                    
                    .user-name {
                        font-size: 1.3rem;
                        font-weight: bold;
                        margin-bottom: 0.5rem;
                    }
                    
                    .user-card-number {
                        font-size: 1.1rem;
                        margin-bottom: 0.5rem;
                        font-family: 'Courier New', monospace;
                    }
                    
                    .user-balance {
                        font-size: 1.5rem;
                        font-weight: bold;
                    }
                    
                    /* Админ-панель */
                    .admin-table {
                        width: 100%;
                        border-collapse: collapse;
                        margin-top: 1rem;
                    }
                    
                    .admin-table th, .admin-table td {
                        border: 1px solid #ddd;
                        padding: 0.5rem;
                        text-align: left;
                    }
                    
                    .admin-table th {
                        background-color: #f8f9fa;
                        font-weight: bold;
                    }
                    
                    .admin-table tr:nth-child(even) {
                        background-color: #f8f9fa;
                    }
                    
                    /* Центральное уведомление об успешной операции */
                    .success-notification {
                        position: fixed;
                        top: 50%;
                        left: 50%;
                        transform: translate(-50%, -50%) scale(0);
                        background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
                        color: white;
                        padding: 2rem 3rem;
                        border-radius: 20px;
                        box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
                        text-align: center;
                        z-index: 10000;
                        opacity: 0;
                        transition: all 0.4s cubic-bezier(0.68, -0.55, 0.265, 1.55);
                        min-width: 300px;
                        max-width: 500px;
                    }
                    
                    .success-notification.show {
                        transform: translate(-50%, -50%) scale(1);
                        opacity: 1;
                    }
                    
                    .success-icon {
                        font-size: 3rem;
                        margin-bottom: 1rem;
                        animation: checkmark 0.6s ease-in-out 0.3s both;
                    }
                    
                    .success-title {
                        font-size: 1.5rem;
                        font-weight: bold;
                        margin-bottom: 0.5rem;
                        animation: slideInUp 0.5s ease-out 0.5s both;
                    }
                    
                    .success-details {
                        font-size: 1.1rem;
                        margin-bottom: 0.5rem;
                        animation: slideInUp 0.5s ease-out 0.7s both;
                    }
                    
                    .success-balance {
                        font-size: 1.3rem;
                        font-weight: bold;
                        background: rgba(255, 255, 255, 0.2);
                        padding: 0.5rem 1rem;
                        border-radius: 10px;
                        margin-top: 1rem;
                        animation: slideInUp 0.5s ease-out 0.9s both;
                    }
                    
                    @keyframes checkmark {
                        0% {
                            transform: scale(0) rotate(0deg);
                        }
                        50% {
                            transform: scale(1.2) rotate(180deg);
                        }
                        100% {
                            transform: scale(1) rotate(360deg);
                        }
                    }
                    
                    @keyframes slideInUp {
                        0% {
                            opacity: 0;
                            transform: translateY(20px);
                        }
                        100% {
                            opacity: 1;
                            transform: translateY(0);
                        }
                    }
                    
                    .notification-overlay {
                        position: fixed;
                        top: 0;
                        left: 0;
                        width: 100%;
                        height: 100%;
                        background: rgba(0, 0, 0, 0.5);
                        z-index: 9999;
                        opacity: 0;
                        transition: opacity 0.3s ease;
                        pointer-events: none;
                    }
                    
                    .notification-overlay.show {
                        opacity: 1;
                        pointer-events: auto;
                    }
                    
                    /* Фиолетовые кнопки для операций */
                    #operationsModal .btn {
                        background: linear-gradient(135deg, #6f42c1 0%, #e83e8c 100%);
                        color: white;
                        border: none;
                        padding: 1rem 1.5rem;
                        border-radius: 10px;
                        cursor: pointer;
                        font-size: 1rem;
                        font-weight: bold;
                        margin: 0.5rem;
                        transition: all 0.3s ease;
                        box-shadow: 0 4px 15px rgba(111, 66, 193, 0.3);
                    }
                    
                    #operationsModal .btn:hover {
                        transform: translateY(-2px);
                        box-shadow: 0 6px 20px rgba(111, 66, 193, 0.4);
                    }
                    
                    #operationsModal .btn-secondary {
                        background: linear-gradient(135deg, #dc3545 0%, #fd7e14 100%);
                        color: white;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="logo">🏦</div>
                    <h1 class="title">Flux Банк Терминал</h1>
                    
                    <!-- Информация о пользователе (скрыта по умолчанию) -->
                    <div id="userInfo" class="user-info" style="display: none;">
                        <div class="user-card">
                            <div class="user-name" id="userName">Имя пользователя</div>
                            <div class="user-card-number" id="userCardNumber">0000 0000 0000 0000</div>
                            <div class="user-balance" id="userBalance">0 ₽</div>
                        </div>
                        <div style="text-align: center; margin-top: 1rem;">
                            <button class="btn" onclick="showOperationsModal()" style="background: linear-gradient(135deg, #6f42c1 0%, #e83e8c 100%); color: white; font-size: 1.1rem; padding: 1rem 2rem;">
                                🏦 Банковские операции
                            </button>
                        </div>
                    </div>
                    
                    <div class="buttons">
                        <button class="btn" onclick="showAuthModal()">💳 Вставить карту</button>
                        <button class="btn" onclick="showRegisterModal()">📝 Регистрация новой карты</button>
                        <button class="btn" onclick="showShopModal()">🛒 Магазин</button>
                        <button class="btn" onclick="showAdminPanel()" style="background: rgba(255, 193, 7, 0.3);">👨‍💼 Админ-панель</button>
                    </div>
                    <div class="demo-info">
                        <strong>Демо данные:</strong><br>
                        Номер карты: 0001759630275319<br>
                        PIN код: 1234
                    </div>
                </div>

                <!-- Центральное уведомление об успешной операции -->
                <div id="notificationOverlay" class="notification-overlay"></div>
                <div id="successNotification" class="success-notification">
                    <div class="success-icon">✅</div>
                    <div class="success-title">Операция успешно проведена!</div>
                    <div class="success-details" id="successDetails">Детали операции</div>
                    <div class="success-balance" id="successBalance">Новый баланс: 0 ₽</div>
                    <button onclick="hideSuccessNotification()" style="
                        background: rgba(255, 255, 255, 0.2);
                        border: 1px solid rgba(255, 255, 255, 0.3);
                        color: white;
                        padding: 0.5rem 1rem;
                        border-radius: 5px;
                        cursor: pointer;
                        margin-top: 1rem;
                        font-size: 0.9rem;
                    ">Закрыть</button>
                </div>

                <!-- Модальное окно аутентификации -->
                <div id="authModal" class="modal">
                    <div class="modal-content">
                        <span class="close" onclick="closeModal('authModal')">&times;</span>
                        <h2>💳 Аутентификация</h2>
                        <form id="authForm">
                            <div class="form-group">
                                <label for="cardNumber">Номер карты:</label>
                                <input type="text" id="cardNumber" placeholder="0001759630275319" required>
                            </div>
                            <div class="form-group">
                                <label for="pin">PIN код:</label>
                                <input type="password" id="pin" placeholder="1234" required>
                            </div>
                            <button type="submit" class="btn-primary">Войти</button>
                        </form>
                    </div>
                </div>

                <!-- Модальное окно операций -->
                <div id="operationsModal" class="modal">
                    <div class="modal-content">
                        <span class="close" onclick="closeModal('operationsModal')">&times;</span>
                        <h2>🏦 Банковские операции</h2>
                        <div id="balanceDisplay" class="balance-display" style="display: none;">
                            Баланс: <span id="currentBalance">0</span> ₽
                        </div>
                        <div class="buttons">
                            <button class="btn" onclick="checkBalance()">💰 Проверить баланс</button>
                            <button class="btn" onclick="showWithdrawModal()">💸 Снять наличные</button>
                            <button class="btn" onclick="showDepositModal()">💳 Пополнить счет</button>
                            <button class="btn" onclick="showTransferModal()">🔄 Перевод</button>
                            <button class="btn-secondary" onclick="logout()">🚪 Выйти</button>
                        </div>
                    </div>
                </div>

                <!-- Модальное окно снятия наличных -->
                <div id="withdrawModal" class="modal">
                    <div class="modal-content">
                        <span class="close" onclick="closeModal('withdrawModal')">&times;</span>
                        <h2>💸 Снятие наличных</h2>
                        <form id="withdrawForm">
                            <div class="form-group">
                                <label for="withdrawAmount">Сумма:</label>
                                <input type="number" id="withdrawAmount" placeholder="Введите сумму" required>
                            </div>
                            <div class="buttons">
                                <button type="button" class="btn-secondary" onclick="quickWithdraw(1000)">1000 ₽</button>
                                <button type="button" class="btn-secondary" onclick="quickWithdraw(3000)">3000 ₽</button>
                                <button type="button" class="btn-secondary" onclick="quickWithdraw(5000)">5000 ₽</button>
                                <button type="button" class="btn-secondary" onclick="quickWithdraw(10000)">10000 ₽</button>
                            </div>
                            <button type="submit" class="btn-primary">Снять</button>
                        </form>
                    </div>
                </div>

                <!-- Модальное окно пополнения -->
                <div id="depositModal" class="modal">
                    <div class="modal-content">
                        <span class="close" onclick="closeModal('depositModal')">&times;</span>
                        <h2>💳 Пополнение счета</h2>
                        <form id="depositForm">
                            <div class="form-group">
                                <label for="depositAmount">Сумма:</label>
                                <input type="number" id="depositAmount" placeholder="Введите сумму" required>
                            </div>
                            <button type="submit" class="btn-primary">Пополнить</button>
                        </form>
                    </div>
                </div>

                <!-- Модальное окно перевода -->
                <div id="transferModal" class="modal">
                    <div class="modal-content">
                        <span class="close" onclick="closeModal('transferModal')">&times;</span>
                        <h2>🔄 Перевод</h2>
                        <form id="transferForm">
                            <div class="form-group">
                                <label for="toCard">Номер карты получателя:</label>
                                <input type="text" id="toCard" placeholder="Введите номер карты" required>
                            </div>
                            <div class="form-group">
                                <label for="transferAmount">Сумма:</label>
                                <input type="number" id="transferAmount" placeholder="Введите сумму" required>
                            </div>
                            <button type="submit" class="btn-primary">Перевести</button>
                        </form>
                    </div>
                </div>

                <!-- Модальное окно регистрации -->
                <div id="registerModal" class="modal">
                    <div class="modal-content">
                        <span class="close" onclick="closeModal('registerModal')">&times;</span>
                        <h2>📝 Регистрация новой карты</h2>
                        <form id="registerForm">
                            <div class="form-group">
                                <label for="fullName">ФИО:</label>
                                <input type="text" id="fullName" placeholder="Иванов Иван Иванович" required>
                            </div>
                            <div class="form-group">
                                <label for="phone">Номер телефона:</label>
                                <input type="text" id="phone" placeholder="79235831058" required>
                            </div>
                            <div class="form-group">
                                <label for="accountType">Тип счета:</label>
                                <select id="accountType" required>
                                    <option value="CHECKING">Расчетный счет</option>
                                    <option value="SAVINGS">Сберегательный счет</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label for="initialBalance">Начальный баланс:</label>
                                <input type="number" id="initialBalance" placeholder="1000" required>
                            </div>
                            <button type="submit" class="btn-primary">Создать карту</button>
                        </form>
                    </div>
                </div>

                <!-- Модальное окно магазина -->
                <div id="shopModal" class="modal">
                    <div class="modal-content">
                        <span class="close" onclick="closeModal('shopModal')">&times;</span>
                        <h2>🛒 Магазин</h2>
                        <div id="productsContainer">
                            <p>Загрузка товаров...</p>
                        </div>
                    </div>
                </div>

                <!-- Модальное окно админ-панели -->
                <div id="adminModal" class="modal">
                    <div class="modal-content" style="max-width: 800px;">
                        <span class="close" onclick="closeModal('adminModal')">&times;</span>
                        <h2>👨‍💼 Админ-панель</h2>
                        <div id="adminContent">
                            <p>Загрузка данных...</p>
                        </div>
                    </div>
                </div>

                <script>
                    let currentCard = null;
                    let currentBalance = 0;
                    let currentUser = null;

                    // Показать модальное окно
                    function showModal(modalId) {
                        document.getElementById(modalId).style.display = 'block';
                    }

                    // Закрыть модальное окно
                    function closeModal(modalId) {
                        document.getElementById(modalId).style.display = 'none';
                    }

                    // Показать аутентификацию
                    function showAuthModal() {
                        showModal('authModal');
                    }

                    // Показать регистрацию
                    function showRegisterModal() {
                        showModal('registerModal');
                    }

                    // Показать магазин
                    function showShopModal() {
                        showModal('shopModal');
                        loadProducts();
                    }

                    // Показать админ-панель
                    function showAdminPanel() {
                        showModal('adminModal');
                        loadAdminData();
                    }

                    // Показать операции
                    function showOperationsModal() {
                        showModal('operationsModal');
                        checkBalance();
                    }

                    // Показать снятие наличных
                    function showWithdrawModal() {
                        showModal('withdrawModal');
                    }

                    // Показать пополнение
                    function showDepositModal() {
                        showModal('depositModal');
                    }

                    // Показать перевод
                    function showTransferModal() {
                        showModal('transferModal');
                    }

                    // Быстрое снятие
                    function quickWithdraw(amount) {
                        document.getElementById('withdrawAmount').value = amount;
                    }

                    // Выход
                    function logout() {
                        currentCard = null;
                        currentBalance = 0;
                        currentUser = null;
                        hideUserInfo();
                        closeModal('operationsModal');
                        showAlert('Вы вышли из системы', 'success');
                    }

                    // Обновление информации о пользователе
                    function updateUserInfo() {
                        if (currentUser) {
                            document.getElementById('userName').textContent = currentUser.fullName;
                            document.getElementById('userCardNumber').textContent = currentUser.cardNumber;
                            document.getElementById('userBalance').textContent = currentUser.balance + ' ₽';
                            document.getElementById('userInfo').style.display = 'block';
                        }
                    }

                    // Скрытие информации о пользователе
                    function hideUserInfo() {
                        document.getElementById('userInfo').style.display = 'none';
                    }

                    // Загрузка данных админ-панели
                    async function loadAdminData() {
                        try {
                            const users = await apiCall('/admin/users');
                            const container = document.getElementById('adminContent');
                            
                            let html = '<h3>👥 Все пользователи</h3>';
                            html += '<table class="admin-table">';
                            html += '<tr><th>ID</th><th>ФИО</th><th>Телефон</th><th>Карта</th><th>Баланс</th><th>Дата создания</th></tr>';
                            
                            users.forEach(user => {
                                html += `<tr>
                                    <td>${user.id}</td>
                                    <td>${user.fullName}</td>
                                    <td>${user.phone}</td>
                                    <td>${user.cardNumber}</td>
                                    <td>${user.balance} ₽</td>
                                    <td>${new Date(user.createdAt).toLocaleString()}</td>
                                </tr>`;
                            });
                            
                            html += '</table>';
                            container.innerHTML = html;
                        } catch (error) {
                            document.getElementById('adminContent').innerHTML = 
                                '<p>Ошибка загрузки данных: ' + error.message + '</p>';
                        }
                    }

                    // Показать уведомление (теперь используем центральное уведомление)
                    function showAlert(message, type = 'success') {
                        // Для успешных операций используем центральное уведомление
                        if (type === 'success') {
                            showSuccessNotification('info', 0, 0, message);
                        } else {
                            // Для ошибок показываем простое уведомление
                            const alert = document.createElement('div');
                            alert.className = `alert alert-${type}`;
                            alert.textContent = message;
                            document.body.appendChild(alert);
                            setTimeout(() => alert.remove(), 3000);
                        }
                    }
                    
                    // Показать центральное уведомление об успешной операции
                    function showSuccessNotification(operationType, amount, newBalance, details = '') {
                        const overlay = document.getElementById('notificationOverlay');
                        const notification = document.getElementById('successNotification');
                        const detailsEl = document.getElementById('successDetails');
                        const balanceEl = document.getElementById('successBalance');
                        
                        // Настройка контента в зависимости от типа операции
                        let operationText = '';
                        
                        switch(operationType) {
                            case 'withdraw':
                                operationText = `Снято: ${amount} ₽`;
                                break;
                            case 'deposit':
                                operationText = `Пополнено: ${amount} ₽`;
                                break;
                            case 'transfer':
                                operationText = `Переведено: ${amount} ₽`;
                                break;
                            case 'purchase':
                                operationText = `Покупка: ${amount} ₽`;
                                break;
                            case 'login':
                                operationText = `Добро пожаловать!`;
                                break;
                            case 'info':
                                operationText = details;
                                break;
                            default:
                                operationText = `Операция: ${amount} ₽`;
                        }
                        
                        detailsEl.textContent = operationText + (details ? ` (${details})` : '');
                        balanceEl.textContent = `Новый баланс: ${newBalance} ₽`;
                        
                        // Показать уведомление
                        overlay.classList.add('show');
                        notification.classList.add('show');
                        
                        // Автоматически скрыть через 4 секунды
                        setTimeout(() => {
                            hideSuccessNotification();
                        }, 4000);
                    }
                    
                    // Скрыть центральное уведомление
                    function hideSuccessNotification() {
                        const overlay = document.getElementById('notificationOverlay');
                        const notification = document.getElementById('successNotification');
                        
                        overlay.classList.remove('show');
                        notification.classList.remove('show');
                    }
                    
                    // Закрытие уведомления по клику на overlay
                    document.getElementById('notificationOverlay').addEventListener('click', hideSuccessNotification);
                    
                    // Принудительно скрыть overlay при загрузке страницы
                    document.addEventListener('DOMContentLoaded', function() {
                        hideSuccessNotification();
                    });

                    // API вызовы
                    async function apiCall(url, method = 'GET', data = null) {
                        try {
                            const options = {
                                method,
                                headers: {
                                    'Content-Type': 'application/json',
                                }
                            };
                            if (data) {
                                options.body = JSON.stringify(data);
                            }
                            const response = await fetch(url, options);
                            const result = await response.json();
                            if (!response.ok) {
                                throw new Error(result.error || 'Ошибка сервера');
                            }
                            return result;
                        } catch (error) {
                            console.error('API Error:', error);
                            showAlert(error.message, 'error');
                            throw error;
                        }
                    }

                    // Аутентификация
                    document.getElementById('authForm').addEventListener('submit', async (e) => {
                        e.preventDefault();
                        const cardNumber = document.getElementById('cardNumber').value;
                        const pin = document.getElementById('pin').value;
                        
                        try {
                            const result = await apiCall('/api/auth', 'POST', { cardNumber, pin });
                            if (result.success) {
                                currentCard = cardNumber;
                                currentUser = result.user;
                                updateUserInfo();
                                closeModal('authModal');
                                
                                // Показываем уведомление о входе
                                showSuccessNotification('login', 0, result.user.balance, `Карта: ${cardNumber}`);
                            }
                        } catch (error) {
                            showAlert('Ошибка аутентификации: ' + error.message, 'error');
                        }
                    });

                    // Проверка баланса
                    async function checkBalance() {
                        if (!currentCard) return;
                        
                        try {
                            const result = await apiCall(`/api/balance/${currentCard}`);
                            currentBalance = result.balance;
                            document.getElementById('currentBalance').textContent = currentBalance;
                            document.getElementById('balanceDisplay').style.display = 'block';
                            
                            // Обновляем информацию о пользователе
                            if (currentUser) {
                                currentUser.balance = result.balance;
                                updateUserInfo();
                            }
                        } catch (error) {
                            showAlert('Ошибка получения баланса: ' + error.message, 'error');
                        }
                    }

                    // Снятие наличных
                    document.getElementById('withdrawForm').addEventListener('submit', async (e) => {
                        e.preventDefault();
                        const amount = parseFloat(document.getElementById('withdrawAmount').value);
                        
                        try {
                            const result = await apiCall('/api/withdraw', 'POST', { 
                                cardNumber: currentCard, 
                                amount 
                            });
                            // Показываем центральное уведомление
                            showSuccessNotification('withdraw', amount, result.newBalance);
                            
                            // Обновляем данные пользователя и UI
                            if (currentUser) {
                                currentUser.balance = result.newBalance;
                                updateUserInfo();
                            }
                            
                            closeModal('withdrawModal');
                            checkBalance();
                        } catch (error) {
                            showAlert('Ошибка снятия: ' + error.message, 'error');
                        }
                    });

                    // Пополнение
                    document.getElementById('depositForm').addEventListener('submit', async (e) => {
                        e.preventDefault();
                        const amount = parseFloat(document.getElementById('depositAmount').value);
                        
                        try {
                            const result = await apiCall('/api/deposit', 'POST', { 
                                cardNumber: currentCard, 
                                amount 
                            });
                            // Показываем центральное уведомление
                            showSuccessNotification('deposit', amount, result.newBalance);
                            
                            // Обновляем данные пользователя и UI
                            if (currentUser) {
                                currentUser.balance = result.newBalance;
                                updateUserInfo();
                            }
                            
                            closeModal('depositModal');
                            checkBalance();
                        } catch (error) {
                            showAlert('Ошибка пополнения: ' + error.message, 'error');
                        }
                    });

                    // Перевод
                    document.getElementById('transferForm').addEventListener('submit', async (e) => {
                        e.preventDefault();
                        const toCard = document.getElementById('toCard').value;
                        const amount = parseFloat(document.getElementById('transferAmount').value);
                        
                        try {
                            const result = await apiCall('/api/transfer', 'POST', { 
                                fromCard: currentCard,
                                toCard, 
                                amount 
                            });
                            // Показываем центральное уведомление
                            showSuccessNotification('transfer', amount, result.newBalance, `на карту ${toCard}`);
                            
                            // Обновляем данные пользователя и UI
                            if (currentUser) {
                                currentUser.balance = result.newBalance;
                                updateUserInfo();
                            }
                            
                            closeModal('transferModal');
                            checkBalance();
                        } catch (error) {
                            showAlert('Ошибка перевода: ' + error.message, 'error');
                        }
                    });

                    // Регистрация
                    document.getElementById('registerForm').addEventListener('submit', async (e) => {
                        e.preventDefault();
                        const formData = {
                            fullName: document.getElementById('fullName').value,
                            phone: document.getElementById('phone').value,
                            accountType: document.getElementById('accountType').value,
                            initialBalance: parseFloat(document.getElementById('initialBalance').value)
                        };
                        
                        try {
                            const result = await apiCall('/api/register', 'POST', formData);
                            showAlert(`Карта создана! Номер: ${result.cardNumber}, PIN: ${result.pin}`, 'success');
                            closeModal('registerModal');
                        } catch (error) {
                            showAlert('Ошибка регистрации: ' + error.message, 'error');
                        }
                    });

                    // Загрузка товаров
                    async function loadProducts() {
                        try {
                            const products = await apiCall('/api/products');
                            const container = document.getElementById('productsContainer');
                            container.innerHTML = '<div class="products-grid"></div>';
                            
                            products.forEach(product => {
                                const productCard = document.createElement('div');
                                productCard.className = 'product-card';
                                productCard.innerHTML = `
                                    <div class="product-name">${product.name}</div>
                                    <div class="product-price">${product.price} ₽</div>
                                    <button class="btn-secondary" onclick="buyProduct(${product.id})">Купить</button>
                                `;
                                container.querySelector('.products-grid').appendChild(productCard);
                            });
                        } catch (error) {
                            document.getElementById('productsContainer').innerHTML = 
                                '<p>Ошибка загрузки товаров: ' + error.message + '</p>';
                        }
                    }

                    // Покупка товара
                    async function buyProduct(productId) {
                        if (!currentCard) {
                            showAlert('Сначала войдите в систему', 'error');
                            return;
                        }
                        
                        try {
                            const result = await apiCall('/api/purchase', 'POST', { 
                                cardNumber: currentCard, 
                                productId, 
                                quantity: 1 
                            });
                            // Показываем центральное уведомление
                            showSuccessNotification('purchase', result.amount || 0, result.newBalance);
                            
                            // Обновляем данные пользователя и UI
                            if (currentUser) {
                                currentUser.balance = result.newBalance;
                                updateUserInfo();
                            }
                            checkBalance();
                        } catch (error) {
                            showAlert('Ошибка покупки: ' + error.message, 'error');
                        }
                    }

                    // Закрытие модальных окон по клику вне их
                    window.onclick = function(event) {
                        const modals = document.querySelectorAll('.modal');
                        modals.forEach(modal => {
                            if (event.target === modal) {
                                modal.style.display = 'none';
                            }
                        });
                    }
                </script>
            </body>
            </html>
            """;
    }
}
