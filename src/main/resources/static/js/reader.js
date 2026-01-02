// 读者页面JavaScript

let currentTab = 'borrow';

// 切换标签页
function switchTab(tabName, event) {
    currentTab = tabName;
    document.querySelectorAll('.nav-tab').forEach(tab => tab.classList.remove('active'));
    document.querySelectorAll('.tab-content').forEach(content => content.classList.remove('active'));
    if (event && event.target) {
        event.target.classList.add('active');
    } else {
        // 如果没有event，通过tabName找到对应的按钮
        document.querySelectorAll('.nav-tab').forEach(tab => {
            if (tab.textContent.includes(getTabText(tabName))) {
                tab.classList.add('active');
            }
        });
    }
    document.getElementById(tabName).classList.add('active');
    
    // 加载对应数据
    if (tabName === 'borrow') {
        loadCurrentBorrows();
    } else if (tabName === 'books') {
        // 切换到图书查询标签页时，清空搜索框并加载所有图书
        const searchInput = document.getElementById('searchBookName');
        if (searchInput) {
            searchInput.value = '';
        }
        loadBooks();
    } else if (tabName === 'records') {
        showCurrentBorrows();
    } else if (tabName === 'penalties') {
        loadPenalties();
    } else if (tabName === 'profile') {
        loadProfile();
    }
}

// 获取标签页文本（辅助函数）
function getTabText(tabName) {
    const tabTexts = {
        'borrow': '借还书',
        'books': '图书查询',
        'records': '借阅记录',
        'penalties': '罚款信息',
        'profile': '个人信息'
    };
    return tabTexts[tabName] || '';
}

// 搜索图书用于借阅
async function searchBooksForBorrow() {
    const bookName = document.getElementById('borrowSearchBookName')?.value?.trim();
    if (!bookName) {
        showAlert('请输入书名', 'error');
        return;
    }
    
    try {
        const response = await fetch(`/api/reader/books/search?bookName=${encodeURIComponent(bookName)}`, {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        const resultsDiv = document.getElementById('book-search-results');
        if (result.success && result.data && result.data.length > 0) {
            let html = '<div style="background: #f9fafb; padding: 20px; border-radius: 12px; border: 1px solid #e5e7eb;">';
            html += '<h3 style="margin-bottom: 15px; color: #374151;"><i class="fas fa-list"></i> 搜索结果</h3>';
            html += '<div style="display: grid; gap: 12px;">';
            
            result.data.forEach(book => {
                const canBorrow = book.stockQuantity > 0;
                const isbn = book.isbn && book.isbn.trim() ? book.isbn.trim() : '-';
                html += `<div style="background: white; padding: 16px; border-radius: 10px; border: 2px solid ${canBorrow ? '#d1fae5' : '#fee2e2'}; display: flex; justify-content: space-between; align-items: center;">
                    <div style="flex: 1;">
                        <div style="font-weight: 600; font-size: 1.1em; color: #111827; margin-bottom: 8px;">
                            <i class="fas fa-book"></i> ${book.bookName || '未知书名'}
                        </div>
                        <div style="color: #6b7280; font-size: 0.9em; margin-bottom: 4px;">
                            <i class="fas fa-user"></i> 作者：${book.author || '未知'}
                        </div>
                        <div style="color: #6b7280; font-size: 0.9em; margin-bottom: 4px;">
                            <i class="fas fa-building"></i> 出版社：${book.publisher || '未知'}
                        </div>
                        <div style="display: flex; gap: 15px; margin-top: 8px;">
                            <span style="padding: 4px 10px; background: ${canBorrow ? '#d1fae5' : '#fee2e2'}; color: ${canBorrow ? '#065f46' : '#991b1b'}; border-radius: 8px; font-weight: 600; font-size: 0.85em;">
                                库存：${book.stockQuantity || 0}
                            </span>
                            <span style="padding: 4px 10px; background: #e0e7ff; color: #3730a3; border-radius: 8px; font-weight: 600; font-size: 0.85em;">
                                ISBN：${isbn}
                            </span>
                        </div>
                    </div>
                    <div style="margin-left: 20px;">
                        ${canBorrow ? 
                            `<button class="btn btn-primary" onclick="borrowBookById('${book.bookId}', '${book.bookName}')" style="white-space: nowrap;">
                                <i class="fas fa-hand-holding"></i> 借阅
                            </button>` : 
                            `<button class="btn btn-secondary" disabled style="white-space: nowrap; opacity: 0.6;">
                                <i class="fas fa-ban"></i> 无库存
                            </button>`
                        }
                    </div>
                </div>`;
            });
            
            html += '</div></div>';
            resultsDiv.innerHTML = html;
        } else {
            resultsDiv.innerHTML = '<div style="text-align: center; padding: 40px; color: #6b7280;"><i class="fas fa-search" style="font-size: 3em; opacity: 0.3; margin-bottom: 15px;"></i><p>未找到相关图书</p></div>';
        }
    } catch (error) {
        console.error('搜索图书错误:', error);
        showAlert('搜索失败: ' + (error.message || '未知错误'), 'error');
    }
}

// 通过图书ID借书
async function borrowBookById(bookId, bookName) {
    if (!confirm(`确定要借阅《${bookName}》吗？`)) {
        return;
    }
    
    try {
        const response = await fetch('/api/reader/borrow', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ bookId }),
            credentials: 'include'
        });
        const result = await response.json();
        showAlert(result.message, result.success ? 'success' : 'error');
        if (result.success) {
            document.getElementById('borrowSearchBookName').value = '';
            document.getElementById('book-search-results').innerHTML = '';
            loadCurrentBorrows();
        }
    } catch (error) {
        showAlert('借书失败: ' + error.message, 'error');
    }
}

// 还书
async function returnBook(recordId) {
    if (!confirm('确定要归还这本图书吗？')) return;
    
    try {
        const response = await fetch('/api/reader/return', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ recordId }),
            credentials: 'include'
        });
        const result = await response.json();
        showAlert(result.message, result.success ? 'success' : 'error');
        if (result.success) {
            loadCurrentBorrows();
        }
    } catch (error) {
        showAlert('还书失败: ' + error.message, 'error');
    }
}

// 显示加载状态
function showLoading(elementId) {
    const element = document.getElementById(elementId);
    if (element) {
        element.innerHTML = '<div style="text-align: center; padding: 40px;"><i class="fas fa-spinner fa-spin" style="font-size: 3em; color: #667eea; margin-bottom: 15px;"></i><p style="color: #6b7280;">加载中...</p></div>';
    }
}

// 加载当前借阅
async function loadCurrentBorrows() {
    const element = document.getElementById('current-borrows-list');
    if (element) {
        showLoading('current-borrows-list');
    }
    try {
        const response = await fetch('/api/reader/borrows/current', {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        if (result.success) {
            const records = result.data || [];
            if (records.length === 0) {
                document.getElementById('current-borrows-list').innerHTML = '<div class="empty-state"><i class="fas fa-book-open" style="font-size: 4em; opacity: 0.3; margin-bottom: 20px;"></i><p>您当前没有借阅的图书</p></div>';
            } else {
                let html = '<table class="table"><thead><tr><th>记录ID</th><th>ISBN号</th><th>书名</th><th>借阅日期</th><th>应还日期</th><th>操作</th></tr></thead><tbody>';
                records.forEach(record => {
                    const dueDate = record.dueDate ? (typeof record.dueDate === 'string' ? new Date(record.dueDate) : new Date(record.dueDate)) : null;
                    const isOverdue = dueDate && dueDate < new Date();
                    // 处理日期格式
                    const borrowDate = record.borrowDate ? (typeof record.borrowDate === 'string' ? new Date(record.borrowDate) : new Date(record.borrowDate)) : null;
                    // 处理ISBN和书名，如果为空则显示"-"
                    const isbn = record.isbn && record.isbn.trim() ? record.isbn.trim() : '-';
                    const bookName = record.bookName && record.bookName.trim() ? record.bookName.trim() : '-';
                    html += `<tr>
                        <td><strong>${record.recordId || '-'}</strong></td>
                        <td>${isbn}</td>
                        <td>${bookName}</td>
                        <td>${borrowDate ? borrowDate.toLocaleDateString('zh-CN') : '-'}</td>
                        <td><span style="color: ${isOverdue ? '#ef4444' : '#6b7280'}; font-weight: 600;">${dueDate ? dueDate.toLocaleDateString('zh-CN') : '-'}</span></td>
                        <td><button class="btn btn-primary btn-sm" onclick="returnBook('${record.recordId}')"><i class="fas fa-undo"></i> 还书</button></td>
                    </tr>`;
                });
                html += '</tbody></table>';
                document.getElementById('current-borrows-list').innerHTML = html;
            }
        } else {
            showAlert(result.message || '加载失败', 'error');
        }
    } catch (error) {
        console.error('加载当前借阅错误:', error);
        showAlert('加载失败: ' + (error.message || '未知错误'), 'error');
    }
}

// 切换借阅记录标签页
function switchBorrowTab(tabType, event) {
    // 更新标签页状态
    const tabs = document.querySelectorAll('#records .nav-tab');
    tabs.forEach(tab => tab.classList.remove('active'));
    if (event && event.target) {
        event.target.classList.add('active');
    }
    
    // 加载对应数据
    if (tabType === 'current') {
        showCurrentBorrows();
    } else {
        showHistoryBorrows();
    }
}

// 显示当前借阅
async function showCurrentBorrows() {
    const recordsList = document.getElementById('records-list');
    if (recordsList) {
        showLoading('records-list');
    }
    try {
        const response = await fetch('/api/reader/borrows/current', {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        if (result.success) {
            const records = result.data || [];
            if (records.length === 0) {
                document.getElementById('records-list').innerHTML = '<div class="empty-state"><i class="fas fa-book-open" style="font-size: 4em; opacity: 0.3; margin-bottom: 20px;"></i><p>您当前没有借阅的图书</p></div>';
            } else {
                let html = '<table class="table"><thead><tr><th>记录ID</th><th>ISBN号</th><th>书名</th><th>借阅日期</th><th>应还日期</th><th>状态</th></tr></thead><tbody>';
                records.forEach(record => {
                    const statusColor = record.status === '在借' ? '#3b82f6' : record.status === '已还' ? '#10b981' : '#ef4444';
                    // 处理日期格式
                    const borrowDate = record.borrowDate ? (typeof record.borrowDate === 'string' ? new Date(record.borrowDate) : new Date(record.borrowDate)) : null;
                    const dueDate = record.dueDate ? (typeof record.dueDate === 'string' ? new Date(record.dueDate) : new Date(record.dueDate)) : null;
                    // 处理ISBN和书名，如果为空则显示"-"
                    const isbn = record.isbn && record.isbn.trim() ? record.isbn.trim() : '-';
                    const bookName = record.bookName && record.bookName.trim() ? record.bookName.trim() : '-';
                    html += `<tr>
                        <td><strong>${record.recordId || '-'}</strong></td>
                        <td>${isbn}</td>
                        <td>${bookName}</td>
                        <td>${borrowDate ? borrowDate.toLocaleDateString('zh-CN') : '-'}</td>
                        <td>${dueDate ? dueDate.toLocaleDateString('zh-CN') : '-'}</td>
                        <td><span style="padding: 4px 12px; background: ${statusColor}20; color: ${statusColor}; border-radius: 12px; font-weight: 600;">${record.status || '-'}</span></td>
                    </tr>`;
                });
                html += '</tbody></table>';
                document.getElementById('records-list').innerHTML = html;
            }
        } else {
            showAlert(result.message || '加载失败', 'error');
        }
    } catch (error) {
        console.error('加载当前借阅错误:', error);
        showAlert('加载失败: ' + (error.message || '未知错误'), 'error');
    }
}

// 显示历史借阅
async function showHistoryBorrows() {
    const recordsList = document.getElementById('records-list');
    if (recordsList) {
        showLoading('records-list');
    }
    try {
        const response = await fetch('/api/reader/borrows/history', {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        if (result.success) {
            const records = result.data || [];
            if (records.length === 0) {
                document.getElementById('records-list').innerHTML = '<div class="empty-state"><i class="fas fa-history" style="font-size: 4em; opacity: 0.3; margin-bottom: 20px;"></i><p>您暂无借阅记录</p></div>';
            } else {
                let html = '<table class="table"><thead><tr><th>记录ID</th><th>ISBN号</th><th>书名</th><th>借阅日期</th><th>应还日期</th><th>归还日期</th><th>状态</th></tr></thead><tbody>';
                records.forEach(record => {
                    const statusColor = record.status === '在借' ? '#3b82f6' : record.status === '已还' ? '#10b981' : '#ef4444';
                    // 处理日期格式
                    const borrowDate = record.borrowDate ? (typeof record.borrowDate === 'string' ? new Date(record.borrowDate) : new Date(record.borrowDate)) : null;
                    const dueDate = record.dueDate ? (typeof record.dueDate === 'string' ? new Date(record.dueDate) : new Date(record.dueDate)) : null;
                    const actualReturnDate = record.actualReturnDate ? (typeof record.actualReturnDate === 'string' ? new Date(record.actualReturnDate) : new Date(record.actualReturnDate)) : null;
                    // 处理ISBN和书名，如果为空则显示"-"
                    const isbn = record.isbn && record.isbn.trim() ? record.isbn.trim() : '-';
                    const bookName = record.bookName && record.bookName.trim() ? record.bookName.trim() : '-';
                    html += `<tr>
                        <td><strong>${record.recordId || '-'}</strong></td>
                        <td>${isbn}</td>
                        <td>${bookName}</td>
                        <td>${borrowDate ? borrowDate.toLocaleDateString('zh-CN') : '-'}</td>
                        <td>${dueDate ? dueDate.toLocaleDateString('zh-CN') : '-'}</td>
                        <td>${actualReturnDate ? actualReturnDate.toLocaleDateString('zh-CN') : '-'}</td>
                        <td><span style="padding: 4px 12px; background: ${statusColor}20; color: ${statusColor}; border-radius: 12px; font-weight: 600;">${record.status || '-'}</span></td>
                    </tr>`;
                });
                html += '</tbody></table>';
                document.getElementById('records-list').innerHTML = html;
            }
        } else {
            showAlert(result.message || '加载失败', 'error');
        }
    } catch (error) {
        console.error('加载历史借阅错误:', error);
        showAlert('加载失败: ' + (error.message || '未知错误'), 'error');
    }
}

// 加载图书列表
async function loadBooks() {
    const booksList = document.getElementById('books-list');
    if (booksList) {
        showLoading('books-list');
    }
    try {
        const response = await fetch('/api/reader/books', {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        if (result.success) {
            const books = result.data || [];
            if (books.length === 0) {
                document.getElementById('books-list').innerHTML = '<div class="empty-state"><i class="fas fa-book" style="font-size: 4em; opacity: 0.3; margin-bottom: 20px;"></i><p>暂无图书</p></div>';
            } else {
                let html = '<table class="table"><thead><tr><th>ISBN号</th><th>书名</th><th>作者</th><th>出版社</th><th>库存</th></tr></thead><tbody>';
                books.forEach(book => {
                    html += `<tr>
                        <td><strong>${book.isbn || '-'}</strong></td>
                        <td>${book.bookName || ''}</td>
                        <td>${book.author || '-'}</td>
                        <td>${book.publisher || '-'}</td>
                        <td><span style="padding: 4px 12px; background: ${book.stockQuantity > 0 ? '#d1fae5' : '#fee2e2'}; color: ${book.stockQuantity > 0 ? '#065f46' : '#991b1b'}; border-radius: 12px; font-weight: 600;">${book.stockQuantity || 0}</span></td>
                    </tr>`;
                });
                html += '</tbody></table>';
                document.getElementById('books-list').innerHTML = html;
            }
        } else {
            showAlert(result.message || '加载失败', 'error');
        }
    } catch (error) {
        console.error('加载图书列表错误:', error);
        showAlert('加载失败: ' + (error.message || '未知错误'), 'error');
    }
}

// 搜索图书
async function searchBooks() {
    const bookName = document.getElementById('searchBookName')?.value?.trim();
    if (!bookName) {
        showAlert('请输入书名', 'error');
        return;
    }
    
    try {
        const response = await fetch(`/api/reader/books/search?bookName=${encodeURIComponent(bookName)}`, {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        if (result.success) {
            const books = result.data || [];
            if (books.length === 0) {
                document.getElementById('books-list').innerHTML = '<div class="empty-state"><i class="fas fa-search" style="font-size: 4em; opacity: 0.3; margin-bottom: 20px;"></i><p>未找到相关图书</p></div>';
            } else {
                let html = '<table class="table"><thead><tr><th>ISBN号</th><th>书名</th><th>作者</th><th>出版社</th><th>库存</th></tr></thead><tbody>';
                books.forEach(book => {
                    html += `<tr>
                        <td><strong>${book.isbn || '-'}</strong></td>
                        <td>${book.bookName || ''}</td>
                        <td>${book.author || '-'}</td>
                        <td>${book.publisher || '-'}</td>
                        <td><span style="padding: 4px 12px; background: ${book.stockQuantity > 0 ? '#d1fae5' : '#fee2e2'}; color: ${book.stockQuantity > 0 ? '#065f46' : '#991b1b'}; border-radius: 12px; font-weight: 600;">${book.stockQuantity || 0}</span></td>
                    </tr>`;
                });
                html += '</tbody></table>';
                document.getElementById('books-list').innerHTML = html;
            }
        } else {
            showAlert(result.message || '搜索失败', 'error');
        }
    } catch (error) {
        console.error('搜索图书错误:', error);
        showAlert('搜索失败: ' + (error.message || '未知错误'), 'error');
    }
}

// 重置图书搜索
function resetBookSearch() {
    // 清空搜索框
    const searchInput = document.getElementById('searchBookName');
    if (searchInput) {
        searchInput.value = '';
    }
    // 重新加载所有图书，恢复查询前的状态
    loadBooks();
}

// 加载罚款信息
async function loadPenalties() {
    const penaltiesList = document.getElementById('penalties-list');
    if (penaltiesList) {
        showLoading('penalties-list');
    }
    try {
        const response = await fetch('/api/reader/penalties', {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        if (result.success) {
            const penalties = result.data || [];
            let html = '';
            if (result.totalUnpaid > 0) {
                html += `<div class="alert alert-warning" style="display: flex; align-items: center; gap: 10px;">
                    <i class="fas fa-exclamation-triangle" style="font-size: 1.5em;"></i>
                    <div>
                        <strong>未缴纳罚款总额: <span style="color: #ef4444; font-size: 1.2em;">${result.totalUnpaid}元</span></strong>
                    </div>
                </div>`;
            }
            if (penalties.length === 0) {
                html += '<div class="empty-state"><i class="fas fa-check-circle" style="font-size: 4em; opacity: 0.3; margin-bottom: 20px; color: #10b981;"></i><p>您暂无罚款记录</p></div>';
            } else {
                html += '<table class="table"><thead><tr><th>罚款ID</th><th>金额</th><th>逾期天数</th><th>生成日期</th><th>状态</th><th>操作</th></tr></thead><tbody>';
                penalties.forEach(penalty => {
                    const statusColor = penalty.status === '已缴纳' ? '#10b981' : '#ef4444';
                    html += `<tr>
                        <td><strong>${penalty.penaltyId || '-'}</strong></td>
                        <td><span style="color: #ef4444; font-weight: 700; font-size: 1.1em;">${penalty.penaltyAmount || 0}元</span></td>
                        <td><span style="padding: 4px 12px; background: #fee2e2; color: #991b1b; border-radius: 12px; font-weight: 600;">${penalty.overdueDays || 0}天</span></td>
                        <td>${penalty.generateDate ? new Date(penalty.generateDate).toLocaleDateString('zh-CN') : '-'}</td>
                        <td><span style="padding: 4px 12px; background: ${statusColor}20; color: ${statusColor}; border-radius: 12px; font-weight: 600;">${penalty.status || '-'}</span></td>
                        <td>${penalty.status === '未缴纳' ? `<button class="btn btn-primary btn-sm" onclick="payPenalty('${penalty.penaltyId}')"><i class="fas fa-money-bill-wave"></i> 缴纳</button>` : '<span style="color: #10b981;"><i class="fas fa-check"></i> 已缴纳</span>'}</td>
                    </tr>`;
                });
                html += '</tbody></table>';
            }
            document.getElementById('penalties-list').innerHTML = html;
        } else {
            showAlert(result.message || '加载失败', 'error');
        }
    } catch (error) {
        console.error('加载罚款信息错误:', error);
        showAlert('加载失败: ' + (error.message || '未知错误'), 'error');
    }
}

// 缴纳罚款
async function payPenalty(penaltyId) {
    if (!confirm('确定要缴纳这笔罚款吗？')) return;
    
    try {
        const response = await fetch('/api/reader/penalties/pay', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ penaltyId }),
            credentials: 'include'
        });
        const result = await response.json();
        showAlert(result.message, result.success ? 'success' : 'error');
        if (result.success) {
            loadPenalties();
        }
    } catch (error) {
        showAlert('缴纳失败: ' + error.message, 'error');
    }
}

// 加载个人信息
async function loadProfile() {
    try {
        const response = await fetch('/api/reader/info', {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        if (result.success) {
            const reader = result.data || {};
            let html = `<div class="user-info">
                <div class="info-item"><span class="info-label">读者ID:</span><span class="info-value">${reader.readerId || '-'}</span></div>
                <div class="info-item"><span class="info-label">姓名:</span><span class="info-value">${reader.name || '-'}</span></div>
                <div class="info-item"><span class="info-label">年龄:</span><span class="info-value">${reader.age || '-'}</span></div>
                <div class="info-item"><span class="info-label">性别:</span><span class="info-value">${reader.gender || '-'}</span></div>
                <div class="info-item"><span class="info-label">电话:</span><span class="info-value">${reader.phone || '-'}</span></div>
                <div class="info-item"><span class="info-label">注册日期:</span><span class="info-value">${reader.registerDate ? new Date(reader.registerDate).toLocaleDateString('zh-CN') : '-'}</span></div>
            </div>`;
            document.getElementById('profile-info').innerHTML = html;
        } else {
            showAlert(result.message || '加载失败', 'error');
        }
    } catch (error) {
        console.error('加载个人信息错误:', error);
        showAlert('加载失败: ' + (error.message || '未知错误'), 'error');
    }
}

// 修改密码
async function changePassword() {
    const oldPassword = document.getElementById('oldPassword').value;
    const newPassword = document.getElementById('newPassword').value;
    
    if (!oldPassword || !newPassword) {
        showAlert('请填写完整信息', 'error');
        return;
    }
    
    try {
        const response = await fetch('/api/reader/change-password', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ oldPassword, newPassword }),
            credentials: 'include'
        });
        const result = await response.json();
        showAlert(result.message, result.success ? 'success' : 'error');
        if (result.success) {
            document.getElementById('oldPassword').value = '';
            document.getElementById('newPassword').value = '';
        }
    } catch (error) {
        showAlert('修改失败: ' + error.message, 'error');
    }
}

// 退出登录
async function logout() {
    try {
        const response = await fetch('/api/auth/logout', { 
            method: 'POST',
            credentials: 'include'
        });
        const result = await response.json();
        window.location.href = result.redirect;
    } catch (error) {
        window.location.href = '/login';
    }
}

// 显示提示信息
function showAlert(message, type) {
    if (!message || message === 'undefined' || message === 'null') {
        message = '操作失败，请稍后重试';
    }
    const container = document.getElementById('alert-container');
    if (container) {
        container.innerHTML = `<div class="alert alert-${type}">${message}</div>`;
        setTimeout(() => {
            if (container) {
                container.innerHTML = '';
            }
        }, 3000);
    } else {
        console.error('alert-container not found');
        alert(message);
    }
}

// 页面加载时初始化
window.addEventListener('load', function() {
    loadCurrentBorrows();
});

