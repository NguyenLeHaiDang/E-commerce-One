const modal = document.getElementById('userModal');
const form = document.getElementById('userForm');
const tableBody = document.getElementById('userTable');

function openUserModal(role) {
    form.reset();
    document.getElementById('userId').value = "";
    document.getElementById('userRole').value = role; // "ADMIN" hoặc "CUSTOMER"
    document.getElementById('modalTitle').innerText = `New ${role}`;
    document.getElementById('passLabel').innerText = "Password";
    document.getElementById('fPassword').required = true;
    modal.classList.remove('hidden');
}

function editUser(userStr) {
    const user = JSON.parse(decodeURIComponent(userStr));

    // Gán dữ liệu vào form
    document.getElementById('userId').value = user.id || "";
    document.getElementById('userRole').value = user.role.replace("ROLE_", ""); // Xóa tiền tố để khớp UI
    document.getElementById('fName').value = user.fullName || "";
    document.getElementById('fEmail').value = user.email || "";
    document.getElementById('fPhone').value = user.phone || "";

    document.getElementById('modalTitle').innerText = `Edit ${user.fullName}`;
    document.getElementById('passLabel').innerText = "Password (Leave blank to keep current)";
    document.getElementById('fPassword').required = false;

    modal.classList.remove('hidden');
}

function closeModal() {
    modal.classList.add('hidden');
}

// Xử lý Gửi Form bằng API (Thêm/Sửa)
form.onsubmit = async function (e) {
    e.preventDefault();
    const formData = new FormData(form);
    const id = formData.get('id');
    const dataToSend = Object.fromEntries(formData);

    try {
        const response = await fetch(id ? `/api/users/${id}` : '/api/users', {
            method: id ? 'PUT' : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(dataToSend)
        });

        if (response.ok) {
            alert(id ? "User Updated!" : "User Created!");
            closeModal();
            loadUsers(); // Load lại bảng không cần F5
        } else {
            const errorMsg = await response.text();
            alert("Error: " + errorMsg);
        }
    } catch (err) {
        console.error("Submit Error: ", err);
    }
};

// Gọi API thay đổi trạng thái Active/Inactive
async function toggleUserStatus(id, isEnabled) {
    try {
        const response = await fetch(`/api/users/${id}/toggle?status=${isEnabled}`, {
            method: 'POST'
        });
        if (!response.ok) throw new Error("Server Error");
    } catch (error) {
        alert("Failed to update status.");
        loadUsers(); // Render lại nếu lỗi
    }
}

// Hàm Load danh sách User từ Backend
async function loadUsers() {
    try {
        const res = await fetch('/api/users');
        const users = await res.json();

        if (users.length === 0) {
            tableBody.innerHTML = `<tr><td colspan="5" class="px-8 py-10 text-center text-gray-400 font-bold">No users found.</td></tr>`;
            return;
        }

        let html = '';
        users.forEach(user => {
            const initial = user.fullName ? user.fullName.charAt(0).toUpperCase() : '?';
            const roleColor = user.role === 'ROLE_ADMIN' ? 'bg-amber-100 text-amber-700' : 'bg-blue-100 text-blue-700';
            const displayRole = user.role ? user.role.replace("ROLE_", "") : "UNKNOWN";
            const isChecked = user.isActive ? 'checked' : '';

            // Mã hóa data để truyền vào nút Edit
            const userJsonStr = encodeURIComponent(JSON.stringify(user));

            html += `
            <tr class="hover:bg-slate-50 transition border-b border-gray-100">
                <td class="px-8 py-6 flex items-center space-x-4">
                    <div class="w-12 h-12 bg-slate-900 rounded-2xl flex items-center justify-center text-amber-50 text-xs font-black">
                        ${initial}
                    </div>
                    <div>
                        <p class="font-black text-slate-800">${user.fullName}</p>
                        <p class="text-[9px] text-gray-400 font-bold uppercase">${displayRole}</p>
                    </div>
                </td>
                <td class="px-8 py-5">
                    <span class="${roleColor} px-3 py-1 rounded-full text-[10px] font-black uppercase tracking-tighter">
                        ${displayRole}
                    </span>
                </td>
                <td class="px-8 py-5 text-gray-500 font-medium">
                    <div class="flex flex-col">
                        <span><i class="far fa-envelope mr-2 text-[10px]"></i>${user.email}</span>
                        <span class="text-[11px]">${user.phone || 'No phone'}</span>
                    </div>
                </td>
                <td class="px-8 py-5">
                    <label class="relative inline-flex items-center cursor-pointer">
                        <input type="checkbox" ${isChecked} onchange="toggleUserStatus(${user.id}, this.checked)" class="sr-only peer">
                        <div class="w-11 h-6 bg-gray-200 peer-focus:outline-none rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-amber-600"></div>
                    </label>
                </td>
                <td class="px-8 py-5 text-right">
                    <button onclick="editUser('${userJsonStr}')" class="ml-auto w-9 h-9 flex items-center justify-center rounded-xl bg-slate-100 text-slate-400 hover:bg-amber-500 hover:text-white transition">
                        <i class="fas fa-pen-nib"></i>
                    </button>
                </td>
            </tr>`;
        });

        tableBody.innerHTML = html;
        filterUsers(); // Chạy bộ lọc sau khi render
    } catch (error) {
        console.error("Fetch Error:", error);
        tableBody.innerHTML = `<tr><td colspan="5" class="px-8 py-10 text-center text-red-500 font-bold">Failed to load data.</td></tr>`;
    }
}

function filterUsers() {
    const searchQuery = document.getElementById('userSearch').value.toLowerCase().trim();
    const roleFilter = document.getElementById('filterRole').value;
    const statusFilter = document.getElementById('filterStatus').value;
    const rows = document.querySelectorAll('#userTable tr');

    rows.forEach(row => {
        const nameEl = row.querySelector('td:nth-child(1) p.font-black');
        if (!nameEl) return; // Bỏ qua hàng loading

        const name = nameEl.textContent.toLowerCase();
        const email = row.querySelector('td:nth-child(3)').textContent.toLowerCase();
        const role = row.querySelector('td:nth-child(2) span').textContent.trim();
        const checkbox = row.querySelector('td:nth-child(4) input[type="checkbox"]');
        const statusValue = checkbox.checked ? 'active' : 'inactive';

        const matchesSearch = name.includes(searchQuery) || email.includes(searchQuery);
        const matchesRole = roleFilter === "" || role === roleFilter;
        const matchesStatus = statusFilter === "" || statusValue === statusFilter;

        row.style.display = (matchesSearch && matchesRole && matchesStatus) ? "" : "none";
    });
}

function resetUserFilters() {
    document.getElementById('userSearch').value = "";
    document.getElementById('filterRole').value = "";
    document.getElementById('filterStatus').value = "";
    filterUsers();
}

// Tải dữ liệu ngay khi load trang
window.onload = loadUsers;