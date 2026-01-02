// 管理员页面JavaScript

let currentTab = 'books';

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
    if (tabName === 'books') {
        loadBooks();
    } else if (tabName === 'readers') {
        loadReaders();
    } else if (tabName === 'overdue') {
        loadOverdue();
    } else if (tabName === 'profile') {
        loadProfile();
    }
}

// 获取标签页文本（辅助函数）
function getTabText(tabName) {
    const tabTexts = {
        'books': '图书管理',
        'readers': '读者管理',
        'borrows': '借阅管理',
        'overdue': '逾期管理',
        'profile': '个人信息'
    };
    return tabTexts[tabName] || '';
}

// 显示加载状态
function showLoading(elementId) {
    const element = document.getElementById(elementId);
    if (element) {
        element.innerHTML = '<div style="text-align: center; padding: 40px;"><i class="fas fa-spinner fa-spin" style="font-size: 3em; color: #667eea; margin-bottom: 15px;"></i><p style="color: #6b7280;">加载中...</p></div>';
    }
}

// 加载图书列表
async function loadBooks() {
    showLoading('books-list');
    try {
        const response = await fetch('/api/admin/books', {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        if (result.success) {
            const books = result.data || [];
            if (books.length === 0) {
                document.getElementById('books-list').innerHTML = '<div class="empty-state"><i class="fas fa-book" style="font-size: 4em; opacity: 0.3; margin-bottom: 20px;"></i><p>暂无图书信息</p></div>';
            } else {
                let html = '<table class="table"><thead><tr><th>ISBN号</th><th>书名</th><th>作者</th><th>出版社</th><th>库存</th><th>操作</th></tr></thead><tbody>';
                books.forEach(book => {
                    html += `<tr>
                        <td><strong>${book.isbn || '-'}</strong></td>
                        <td>${book.bookName || ''}</td>
                        <td>${book.author || '-'}</td>
                        <td>${book.publisher || '-'}</td>
                        <td><span style="padding: 4px 12px; background: ${book.stockQuantity > 0 ? '#d1fae5' : '#fee2e2'}; color: ${book.stockQuantity > 0 ? '#065f46' : '#991b1b'}; border-radius: 12px; font-weight: 600;">${book.stockQuantity || 0}</span></td>
                        <td>
                            <div class="action-buttons">
                                <button class="btn btn-info btn-sm" onclick="showEditBookModal('${book.bookId}')" style="margin-right: 5px;">
                                    <i class="fas fa-edit"></i> 编辑
                                </button>
                                <button class="btn btn-danger btn-sm" onclick="deleteBook('${book.bookId}')">
                                    <i class="fas fa-trash"></i> 删除
                                </button>
                            </div>
                        </td>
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

// 加载读者列表
async function loadReaders() {
    showLoading('readers-list');
    try {
        const response = await fetch('/api/admin/readers', {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        if (result.success) {
            const readers = result.data || [];
            if (readers.length === 0) {
                document.getElementById('readers-list').innerHTML = '<div class="empty-state"><i class="fas fa-users" style="font-size: 4em; opacity: 0.3; margin-bottom: 20px;"></i><p>暂无读者信息</p></div>';
            } else {
                let html = '<table class="table"><thead><tr><th>读者ID</th><th>姓名</th><th>性别</th><th>电话</th><th>注册日期</th><th>操作</th></tr></thead><tbody>';
                readers.forEach(reader => {
                    html += `<tr>
                        <td><strong>${reader.readerId}</strong></td>
                        <td>${reader.name || ''}</td>
                        <td>${reader.gender || '-'}</td>
                        <td>${reader.phone || '-'}</td>
                        <td>${reader.registerDate ? new Date(reader.registerDate).toLocaleDateString('zh-CN') : '-'}</td>
                        <td>
                            <div class="action-buttons">
                                <button class="btn btn-info btn-sm" onclick="resetPassword('${reader.readerId}')">
                                    <i class="fas fa-key"></i> 重置密码
                                </button>
                                <button class="btn btn-danger btn-sm" onclick="deleteReader('${reader.readerId}')">
                                    <i class="fas fa-trash"></i> 删除
                                </button>
                            </div>
                        </td>
                    </tr>`;
                });
                html += '</tbody></table>';
                document.getElementById('readers-list').innerHTML = html;
            }
        } else {
            showAlert(result.message || '加载失败', 'error');
        }
    } catch (error) {
        console.error('加载读者列表错误:', error);
        showAlert('加载失败: ' + (error.message || '未知错误'), 'error');
    }
}

// 加载逾期记录
async function loadOverdue() {
    showLoading('overdue-list');
    try {
        const response = await fetch('/api/admin/overdue', {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        if (result.success) {
            const records = result.data || [];
            if (records.length === 0) {
                document.getElementById('overdue-list').innerHTML = '<div class="empty-state"><i class="fas fa-check-circle" style="font-size: 4em; opacity: 0.3; margin-bottom: 20px; color: #10b981;"></i><p>暂无逾期记录，太好了！</p></div>';
            } else {
                let html = '<table class="table"><thead><tr><th>记录ID</th><th>读者ID</th><th>图书ID</th><th>借阅日期</th><th>应还日期</th><th>状态</th></tr></thead><tbody>';
                records.forEach(record => {
                    const dueDate = record.dueDate ? new Date(record.dueDate) : null;
                    const isOverdue = dueDate && dueDate < new Date();
                    html += `<tr>
                        <td><strong>${record.recordId}</strong></td>
                        <td>${record.readerId}</td>
                        <td>${record.bookId}</td>
                        <td>${record.borrowDate ? new Date(record.borrowDate).toLocaleDateString('zh-CN') : '-'}</td>
                        <td><span style="color: ${isOverdue ? '#ef4444' : '#6b7280'}; font-weight: 600;">${dueDate ? dueDate.toLocaleDateString('zh-CN') : '-'}</span></td>
                        <td><span style="padding: 4px 12px; background: #fee2e2; color: #991b1b; border-radius: 12px; font-weight: 600;">${record.status || '逾期'}</span></td>
                    </tr>`;
                });
                html += '</tbody></table>';
                document.getElementById('overdue-list').innerHTML = html;
            }
        } else {
            showAlert(result.message || '加载失败', 'error');
        }
    } catch (error) {
        console.error('加载逾期记录错误:', error);
        showAlert('加载失败: ' + (error.message || '未知错误'), 'error');
    }
}

// 加载个人信息
async function loadProfile() {
    try {
        const response = await fetch('/api/admin/info', {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        if (result.success) {
            const admin = result.data || {};
            let html = `<div class="user-info">
                <div class="info-item"><span class="info-label">管理员ID:</span><span class="info-value">${admin.adminId || '-'}</span></div>
                <div class="info-item"><span class="info-label">姓名:</span><span class="info-value">${admin.name || '-'}</span></div>
                <div class="info-item"><span class="info-label">工号:</span><span class="info-value">${admin.jobNumber || '-'}</span></div>
                <div class="info-item"><span class="info-label">电话:</span><span class="info-value">${admin.phone || '-'}</span></div>
                <div class="info-item"><span class="info-label">权限级别:</span><span class="info-value">${admin.permissionLevel || '-'}</span></div>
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

// 查询借阅记录
async function searchBorrows() {
    const readerId = document.getElementById('searchReaderId')?.value?.trim();
    if (!readerId) {
        showAlert('请输入读者ID', 'error');
        return;
    }
    
    try {
        const response = await fetch(`/api/admin/borrows/${encodeURIComponent(readerId)}`, {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        if (result.success) {
            const records = result.data || [];
            if (records.length === 0) {
                document.getElementById('borrows-list').innerHTML = '<div class="empty-state"><i class="fas fa-book-open" style="font-size: 4em; opacity: 0.3; margin-bottom: 20px;"></i><p>该读者暂无借阅记录</p></div>';
            } else {
                let html = '<table class="table"><thead><tr><th>记录ID</th><th>图书ID</th><th>借阅日期</th><th>应还日期</th><th>归还日期</th><th>状态</th></tr></thead><tbody>';
                records.forEach(record => {
                    const statusColor = record.status === '在借' ? '#3b82f6' : record.status === '已还' ? '#10b981' : '#ef4444';
                    html += `<tr>
                        <td><strong>${record.recordId || '-'}</strong></td>
                        <td>${record.bookId || '-'}</td>
                        <td>${record.borrowDate ? new Date(record.borrowDate).toLocaleDateString('zh-CN') : '-'}</td>
                        <td>${record.dueDate ? new Date(record.dueDate).toLocaleDateString('zh-CN') : '-'}</td>
                        <td>${record.actualReturnDate ? new Date(record.actualReturnDate).toLocaleDateString('zh-CN') : '-'}</td>
                        <td><span style="padding: 4px 12px; background: ${statusColor}20; color: ${statusColor}; border-radius: 12px; font-weight: 600;">${record.status || '-'}</span></td>
                    </tr>`;
                });
                html += '</tbody></table>';
                document.getElementById('borrows-list').innerHTML = html;
            }
        } else {
            showAlert(result.message || '查询失败', 'error');
        }
    } catch (error) {
        console.error('查询借阅记录错误:', error);
        showAlert('查询失败: ' + (error.message || '未知错误'), 'error');
    }
}

// 加载图书类别到下拉列表
async function loadBookCategories() {
    try {
        const response = await fetch('/api/admin/categories', {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        console.log('类别API返回数据:', JSON.stringify(result, null, 2)); // 详细调试信息
        
        const select = document.getElementById('bookCategorySelect');
        if (!select) {
            console.error('找不到bookCategorySelect元素');
            return;
        }
        
        if (result.success && result.data && Array.isArray(result.data) && result.data.length > 0) {
            // 清空现有选项
            select.innerHTML = '<option value="">请选择图书类别（可选）</option>';
            
            let addedCount = 0;
            // 添加类别选项
            result.data.forEach((category, index) => {
                console.log(`处理类别 ${index}:`, category);
                
                // 尝试多种字段名访问方式（兼容不同的序列化格式）
                const categoryId = category.categoryId || category.category_id || category.id;
                const categoryName = category.categoryName || category.category_name || category.name;
                const status = category.status;
                
                console.log(`类别ID: ${categoryId}, 名称: ${categoryName}, 状态: ${status}`);
                
                // 如果status存在且不为'可用'，则跳过；否则显示所有类别
                if (!status || status === '可用') {
                    if (categoryId && categoryName) {
                        const option = document.createElement('option');
                        option.value = categoryId;
                        option.textContent = `${categoryName} (${categoryId})`;
                        select.appendChild(option);
                        addedCount++;
                        console.log(`已添加类别: ${categoryName} (${categoryId})`);
                    } else {
                        console.warn('类别数据缺少必要字段:', category);
                    }
                } else {
                    console.log(`跳过状态为"${status}"的类别: ${categoryName}`);
                }
            });
            
            // 如果添加了选项，显示成功信息
            if (addedCount > 0) {
                console.log(`成功加载 ${addedCount} 个类别到下拉列表`);
            } else {
                console.warn('没有可用的类别数据被添加');
            }
        } else {
            console.warn('类别数据为空或格式不正确:', result);
            if (result.success === false) {
                console.error('API返回错误:', result.message);
            }
            // 如果加载失败，至少保留默认选项
            select.innerHTML = '<option value="">请选择图书类别（可选）</option>';
        }
    } catch (error) {
        console.error('加载图书类别错误:', error);
        const select = document.getElementById('bookCategorySelect');
        if (select) {
            select.innerHTML = '<option value="">加载类别失败，请手动输入类别ID</option>';
        }
    }
}

// 显示添加图书模态框
function showAddBookModal() {
    const modal = document.getElementById('addBookModal');
    if (modal) {
        modal.classList.add('active');
    }
}

// 显示添加读者模态框
function showAddReaderModal() {
    document.getElementById('addReaderModal').classList.add('active');
}

// 显示编辑图书模态框
async function showEditBookModal(bookId) {
    try {
        const response = await fetch(`/api/admin/books/${bookId}`, {
            credentials: 'include'
        });
        if (!response.ok) {
            throw new Error(`HTTP错误: ${response.status}`);
        }
        const result = await response.json();
        
        if (result.success && result.data) {
            const book = result.data;
            document.getElementById('editBookId').value = book.bookId || '';
            document.getElementById('editBookName').value = book.bookName || '';
            document.getElementById('editAuthor').value = book.author || '';
            document.getElementById('editPublisher').value = book.publisher || '';
            document.getElementById('editIsbn').value = book.isbn || '';
            document.getElementById('editStockQuantity').value = book.stockQuantity || 0;
            document.getElementById('editBookCategorySelect').value = book.categoryId || '';
            document.getElementById('editBookModal').classList.add('active');
        } else {
            showAlert(result.message || '获取图书信息失败', 'error');
        }
    } catch (error) {
        showAlert('获取图书信息失败: ' + error.message, 'error');
    }
}

// 关闭模态框
function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('active');
}

// 添加图书
document.getElementById('addBookForm').addEventListener('submit', async function(e) {
    e.preventDefault();
    
    // 表单验证
    const bookId = e.target.querySelector('[name="bookId"]').value.trim();
    const bookName = e.target.querySelector('[name="bookName"]').value.trim();
    if (!bookId || !bookName) {
        showAlert('请填写图书ID和书名', 'error');
        return;
    }
    
    const formData = new FormData(e.target);
    const book = {};
    formData.forEach((value, key) => {
        if (key === 'stockQuantity') {
            book[key] = parseInt(value) || 0;
        } else if (key === 'categoryId') {
            // 如果categoryId为空，设置为null而不是空字符串
            book[key] = value && value.trim() ? value.trim() : null;
        } else {
            book[key] = value && value.trim() ? value.trim() : null;
        }
    });
    
    try {
        const response = await fetch('/api/admin/books', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(book),
            credentials: 'include'
        });
        const result = await response.json();
        showAlert(result.message, result.success ? 'success' : 'error');
        if (result.success) {
            closeModal('addBookModal');
            e.target.reset();
            loadBooks();
        }
    } catch (error) {
        showAlert('添加失败: ' + error.message, 'error');
    }
});

// 添加读者
document.getElementById('addReaderForm').addEventListener('submit', async function(e) {
    e.preventDefault();
    const formData = new FormData(e.target);
    const reader = {};
    formData.forEach((value, key) => {
        if (key === 'age') {
            reader[key] = value ? parseInt(value) : null;
        } else {
            reader[key] = value;
        }
    });
    reader.registerDate = new Date().toISOString().split('T')[0];
    
    try {
        const response = await fetch('/api/admin/readers', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(reader),
            credentials: 'include'
        });
        const result = await response.json();
        showAlert(result.message, result.success ? 'success' : 'error');
        if (result.success) {
            closeModal('addReaderModal');
            e.target.reset();
            loadReaders();
        }
    } catch (error) {
        showAlert('添加失败: ' + error.message, 'error');
    }
});

// 编辑图书
document.getElementById('editBookForm').addEventListener('submit', async function(e) {
    e.preventDefault();
    const formData = new FormData(e.target);
    const book = {};
    formData.forEach((value, key) => {
        if (key === 'stockQuantity') {
            book[key] = parseInt(value) || 0;
        } else if (key === 'categoryId') {
            book[key] = value && value.trim() ? value.trim() : null;
        } else {
            book[key] = value && value.trim() ? value.trim() : null;
        }
    });
    
    try {
        const response = await fetch('/api/admin/books', {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(book),
            credentials: 'include'
        });
        const result = await response.json();
        showAlert(result.message, result.success ? 'success' : 'error');
        if (result.success) {
            closeModal('editBookModal');
            loadBooks();
        }
    } catch (error) {
        showAlert('更新失败: ' + error.message, 'error');
    }
});

// 删除图书
async function deleteBook(bookId) {
    if (!confirm('确定要删除这本图书吗？')) return;
    
    try {
        const response = await fetch(`/api/admin/books/${bookId}`, {
            method: 'DELETE',
            credentials: 'include'
        });
        const result = await response.json();
        showAlert(result.message, result.success ? 'success' : 'error');
        if (result.success) {
            loadBooks();
        }
    } catch (error) {
        showAlert('删除失败: ' + error.message, 'error');
    }
}

// 删除读者
async function deleteReader(readerId) {
    if (!confirm('确定要删除这个读者吗？')) return;
    
    try {
        const response = await fetch(`/api/admin/readers/${readerId}`, {
            method: 'DELETE',
            credentials: 'include'
        });
        const result = await response.json();
        showAlert(result.message, result.success ? 'success' : 'error');
        if (result.success) {
            loadReaders();
        }
    } catch (error) {
        showAlert('删除失败: ' + error.message, 'error');
    }
}

// 重置读者密码
async function resetPassword(readerId) {
    const newPassword = prompt('请输入新密码:');
    if (!newPassword) return;
    
    try {
        const response = await fetch('/api/admin/readers/reset-password', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ readerId, newPassword }),
            credentials: 'include'
        });
        const result = await response.json();
        showAlert(result.message, result.success ? 'success' : 'error');
    } catch (error) {
        showAlert('重置失败: ' + error.message, 'error');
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
        const response = await fetch('/api/admin/change-password', {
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
    loadBooks();
});

