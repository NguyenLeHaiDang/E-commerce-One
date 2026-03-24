const filterBtn = document.getElementById("filterBtn");
const statusFilter = document.getElementById("statusFilter");
const searchInput = document.getElementById("searchCustomer");
const tableBody = document.getElementById("inquiryTable");

// Load dữ liệu từ Backend
async function loadInquiries() {
    try {
        const response = await fetch('/api/inquiries');
        const inquiries = await response.json();

        // Safety check nếu bảng chưa render kịp
        if (!tableBody) return;

        if (inquiries.length === 0) {
            tableBody.innerHTML = `<tr><td colspan="5" class="px-8 py-10 text-center text-gray-400 font-bold">No customer inquiries found.</td></tr>`;
            return;
        }

        let html = '';
        inquiries.forEach(inq => {
            const dateObj = new Date(inq.createdAt);
            const formattedDate = dateObj.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });

            const isNew = inq.status === 'NEW';
            const statusBadge = isNew
                ? `<span class="bg-yellow-100 text-yellow-700 text-[10px] px-3 py-1 rounded-full font-bold uppercase">New</span>`
                : `<span class="bg-blue-100 text-blue-700 text-[10px] px-3 py-1 rounded-full font-bold uppercase">Replied</span>`;

            // Thêm 1 dòng xử lý tên khách để tránh lỗi dấu nháy đơn
            const safeName = inq.customerName.replace(/'/g, "\\'");

            const actionButtons = isNew
                ? `<button onclick="replyInquiry(${inq.id}, '${inq.email}', '${safeName}')" class="bg-slate-900 text-white px-4 py-2 rounded-lg text-xs font-bold mr-2 hover:bg-amber-600 transition">Reply</button>
       <button onclick="deleteInquiry(${inq.id})" class="bg-gray-300 px-4 py-2 rounded-lg text-xs font-bold hover:bg-red-500 hover:text-white transition"><i class="fas fa-trash"></i></button>`
                : `<button onclick="viewMessage('${inq.message}')" class="bg-slate-900 text-white px-4 py-2 rounded-lg text-xs font-bold hover:bg-amber-600 transition mr-2">View</button>
       <button onclick="deleteInquiry(${inq.id})" class="bg-gray-300 px-4 py-2 rounded-lg text-xs font-bold hover:bg-red-500 hover:text-white transition"><i class="fas fa-trash"></i></button>`;

            html += `
                <tr data-status="${inq.status}" data-customer="${inq.customerName.toLowerCase()}">
                    <td class="px-8 py-6 font-bold">
                        ${inq.customerName}<br>
                        <span class="text-[10px] text-gray-400 font-normal">${inq.email}</span>
                    </td>
                    <td class="px-8 py-6 text-gray-600 max-w-sm truncate" title="${inq.message}">${inq.message}</td>
                    <td class="px-8 py-6 text-gray-500 text-sm">${formattedDate}</td>
                    <td class="px-8 py-6">${statusBadge}</td>
                    <td class="px-8 py-6 text-right">${actionButtons}</td>
                </tr>
            `;
        });
        tableBody.innerHTML = html;
    } catch (error) {
        console.error("Error loading inquiries:", error);
        if (tableBody) {
            tableBody.innerHTML = `<tr><td colspan="5" class="px-8 py-10 text-center text-red-500 font-bold">Failed to load data.</td></tr>`;
        }
    }
}

// Xử lý nút Reply: Vừa mở Gmail, vừa cập nhật Database
async function replyInquiry(id, email, customerName) {
    // 1. Tạo link mở thẳng trang soạn thư của Gmail Web
    const subject = encodeURIComponent("Re: Your Inquiry - Horstore");
    const body = encodeURIComponent(`Dear ${customerName},\n\nThank you for getting in touch with us. Regarding your inquiry:\n\n`);

    // Tham số view=cm&fs=1 của Google giúp mở thẳng cửa sổ Compose (Soạn thư)
    const gmailUrl = `https://mail.google.com/mail/?view=cm&fs=1&to=${email}&su=${subject}&body=${body}`;

    // Mở Gmail ở một tab mới
    window.open(gmailUrl, '_blank');

    // 2. Ngầm gọi API cập nhật trạng thái trong Database thành REPLIED
    try {
        await fetch(`/api/inquiries/${id}/status?status=REPLIED`, { method: 'PUT' });
        loadInquiries(); // Tự động load lại bảng để đổi màu badge sang Replied
    } catch (error) {
        console.error("Error updating status:", error);
    }
}

// Xóa tin nhắn (Close)
async function deleteInquiry(id) {
    if (!confirm("Are you sure you want to close/delete this inquiry?")) return;
    try {
        await fetch(`/api/inquiries/${id}`, { method: 'DELETE' });
        loadInquiries();
    } catch (error) {
        alert("Error deleting inquiry");
    }
}

// Xem tin nhắn
function viewMessage(msg) {
    alert("Customer Message:\n\n" + msg);
}

// Xử lý bộ lọc (Filter)
function applyFilters() {
    if (!statusFilter || !searchInput) return;

    const statusValue = statusFilter.value.toUpperCase();
    const searchValue = searchInput.value.toLowerCase().trim();
    const rows = document.querySelectorAll("#inquiryTable tr[data-status]");

    rows.forEach(row => {
        const rowStatus = row.dataset.status.toUpperCase();
        const rowCustomer = row.dataset.customer;

        const statusMatch = statusValue === "ALL" || rowStatus === statusValue;
        const searchMatch = searchValue === "" || rowCustomer.includes(searchValue);

        row.style.display = (statusMatch && searchMatch) ? "" : "none";
    });
}

// Gắn sự kiện (Event Listeners)
if (filterBtn) filterBtn.addEventListener("click", applyFilters);
if (searchInput) searchInput.addEventListener("keyup", applyFilters);
if (statusFilter) statusFilter.addEventListener("change", applyFilters);

// Load dữ liệu khi vào trang
window.onload = loadInquiries;