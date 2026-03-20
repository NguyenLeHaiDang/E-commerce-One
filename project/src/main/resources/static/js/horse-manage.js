const modal = document.getElementById('horseModal');
const horseForm = document.getElementById('horseForm');
const modalTitle = document.getElementById('modalTitle');
const submitBtn = document.getElementById('submitBtn');

function toggleModal() {
    modal.classList.toggle('hidden');
}

function previewImageUrl(url) {
    const output = document.getElementById('image-preview');
    const placeholder = document.getElementById('preview-placeholder');
    if (url && url.trim() !== "") {
        output.src = url;
        output.classList.remove('hidden');
        placeholder.classList.add('hidden');
    } else {
        output.classList.add('hidden');
        placeholder.classList.remove('hidden');
    }
}

function openCreateModal() {
    horseForm.reset();
    document.querySelector('[name="id"]').value = "";
    // Nhớ đổi tên id trong HTML thành name="statusId"
    const statusInput = document.querySelector('[name="statusId"]');
    if (statusInput) statusInput.value = "1"; // Auto-Available

    modalTitle.innerText = "Register New Steed";
    submitBtn.innerText = "Commit to Registry";
    submitBtn.classList.remove('bg-amber-600');
    submitBtn.classList.add('bg-slate-900');

    // Reset Preview
    document.getElementById('image-preview').classList.add('hidden');
    document.getElementById('preview-placeholder').classList.remove('hidden');

    toggleModal();
}

// Sửa lại để nhận một object chứa toàn bộ data
function openEditModal(horseDataStr) {
    // Giải mã chuỗi JSON thành object
    const horse = JSON.parse(decodeURIComponent(horseDataStr));
    // Thêm 2 dòng này vào trong hàm openEditModal của bạn
    const urlInput = horseForm.querySelector('[name="imageUrl"]');
    if (urlInput) {
        urlInput.value = horse.imageUrl || "";
        previewImageUrl(horse.imageUrl); // Gọi hàm để render ảnh luôn
    }

    // Gán dữ liệu vào các field tương ứng
    horseForm.querySelector('[name="id"]').value = horse.id || "";
    horseForm.querySelector('[name="name"]').value = horse.name || "";
    horseForm.querySelector('[name="color"]').value = horse.color || "";
    horseForm.querySelector('[name="price"]').value = horse.price || "";

    // Gán thêm các trường còn thiếu
    if (horseForm.querySelector('[name="age"]')) horseForm.querySelector('[name="age"]').value = horse.age || "";
    if (horseForm.querySelector('[name="height"]')) horseForm.querySelector('[name="height"]').value = horse.height || "";
    if (horseForm.querySelector('[name="description"]')) horseForm.querySelector('[name="description"]').value = horse.description || "";

    // Nhớ sửa name trong HTML thành dạng camelCase (breedId, genderId, stableId)
    if (horseForm.querySelector('[name="breedId"]')) horseForm.querySelector('[name="breedId"]').value = horse.breedId || 1;
    if (horseForm.querySelector('[name="genderId"]')) horseForm.querySelector('[name="genderId"]').value = horse.genderId || 1;
    if (horseForm.querySelector('[name="stableId"]')) horseForm.querySelector('[name="stableId"]').value = horse.stableId || 1;
    if (horseForm.querySelector('[name="typeId"]')) horseForm.querySelector('[name="typeId"]').value = horse.typeId || 1;
    if (horseForm.querySelector('[name="disciplineId"]')) horseForm.querySelector('[name="disciplineId"]').value = horse.disciplineId || 1;

    modalTitle.innerText = "Modify Horse Profile";
    submitBtn.innerText = "Update Records";
    submitBtn.classList.remove('bg-slate-900');
    submitBtn.classList.add('bg-amber-600');

    toggleModal();
}

horseForm.onsubmit = async function (e) {
    e.preventDefault();
    const formData = new FormData(horseForm);
    const id = formData.get('id');
    const rawData = Object.fromEntries(formData);

    // Chuyển kiểu dữ liệu cho chuẩn
    const dataToSend = {
        ...rawData,
        age: rawData.age ? parseInt(rawData.age) : null,
        height: rawData.height ? parseFloat(rawData.height) : null,
        price: rawData.price ? parseFloat(rawData.price) : null,
        breedId: rawData.breedId ? parseInt(rawData.breedId) : null,
        genderId: rawData.genderId ? parseInt(rawData.genderId) : null,
        stableId: rawData.stableId ? parseInt(rawData.stableId) : null,
        typeId: rawData.typeId ? parseInt(rawData.typeId) : null,
        disciplineId: rawData.disciplineId ? parseInt(rawData.disciplineId) : null,
        statusId: rawData.statusId ? parseInt(rawData.statusId) : 1
    };

    try {
        const response = await fetch(id ? `/api/horses/${id}` : '/api/horses', {
            method: id ? 'PUT' : 'POST',
            headers: {
                'Content-Type': 'application/json' // QUAY LẠI DÙNG JSON
            },
            body: JSON.stringify(dataToSend) // GỬI CHUỖI JSON
        });

        if (response.ok) {
            alert(id ? "Record Updated!" : "Horse Registered!");
            location.reload();
        } else {
            alert("Failed to save data");
        }
    } catch (err) {
        console.error("Submit Error: ", err);
    }
};

function filterHorses() {
    const searchQuery = document.getElementById('horseSearch').value.toLowerCase();
    const breedFilter = document.getElementById('filterBreed').value;
    const statusFilter = document.getElementById('filterStatus').value;

    const rows = document.querySelectorAll('#horseTable tr');

    rows.forEach(row => {
        // Chặn lỗi: Kiểm tra xem có đúng là hàng chứa dữ liệu không
        const nameEl = row.querySelector('td:nth-child(1) p');
        if (!nameEl) return;

        const nameText = nameEl.textContent.toLowerCase();
        const statusText = row.querySelector('td:nth-child(1) span').textContent.trim();
        const breedText = row.querySelector('td:nth-child(2) p').textContent;

        // Lấy ID từ nút Delete để tìm kiếm theo ID
        const deleteBtn = row.querySelector('td:last-child button:last-child');
        const idText = deleteBtn ? deleteBtn.getAttribute('onclick').match(/\d+/)[0] : "";

        const combinedSearchText = `${idText} ${nameText} ${breedText.toLowerCase()}`;

        const matchesSearch = combinedSearchText.includes(searchQuery);
        const matchesBreed = breedFilter === "" || breedText === breedFilter;
        const matchesStatus = statusFilter === "" || statusText === statusFilter;

        if (matchesSearch && matchesBreed && matchesStatus) {
            row.style.display = "";
        } else {
            row.style.display = "none";
        }
    });
}

function resetFilters() {
    document.getElementById('horseSearch').value = "";
    document.getElementById('filterBreed').value = "";
    document.getElementById('filterStatus').value = "";
    filterHorses();
}

function deleteHorse(id) {
    if (!confirm("Are you sure you want to delete this horse?")) return;

    fetch(`/api/horses/${id}`, {
        method: 'DELETE'
    }).then(() => location.reload());
}

async function loadHorses() {
    try {
        const res = await fetch('/api/horses');
        const horses = await res.json();

        const table = document.getElementById('horseTable');

        if (horses.length === 0) {
            table.innerHTML = `
              <tr>
                  <td colspan="6" class="px-8 py-10 text-center text-gray-400 font-bold">
                      No horses found in the inventory.
                  </td>
              </tr>`;
            return;
        }

        let html = '';
        horses.forEach(horse => {
            const imageUrl = horse.imageUrl ? horse.imageUrl : 'https://images.unsplash.com/photo-1553284965-83fd3e82fa5a?w=150';
            const statusName = horse.status ? horse.status : 'Available';
            const breedName = horse.breedName ? horse.breedName : 'N/A';
            const genderName = horse.genderName ? horse.genderName : 'N/A';
            const age = horse.age ? horse.age : '?';
            const height = horse.height ? horse.height + 'm' : 'N/A';
            const color = horse.color ? horse.color : 'N/A';
            const price = horse.price ? horse.price.toLocaleString() : '0';
            const stableName = horse.stableName ? horse.stableName : 'Unassigned';
            const stableLocation = horse.stableLocation ? horse.stableLocation : 'Unknown Location';

            // --- Lấy thêm dữ liệu Type và Discipline ---
            const typeName = horse.typeName ? horse.typeName : 'N/A';
            const disciplineName = horse.disciplineName ? horse.disciplineName : 'N/A';

            // Mã hóa toàn bộ object horse thành chuỗi JSON an toàn cho HTML
            const horseJsonString = encodeURIComponent(JSON.stringify(horse));

            html += `
          <tr class="hover:bg-slate-50 transition" >
              <td class="px-8 py-6 flex items-center space-x-4">
                  <div class="w-14 h-14 bg-gray-100 rounded-2xl overflow-hidden border border-gray-200 shrink-0">
                      <img src="${imageUrl}" class="w-full h-full object-cover" alt="${horse.name}">
                  </div>
                  <div>
                      <p class="font-black text-slate-800">${horse.name}</p>
                      <span class="px-2 py-0.5 bg-green-100 text-green-600 rounded text-[9px] font-black uppercase">${statusName}</span>
                  </div>
              </td>
              <td class="px-8 py-6">
                  <p class="font-bold text-slate-700">${breedName}</p>
                  <p class="text-[9px] text-gray-500 font-bold uppercase tracking-widest mb-0.5">${typeName} | ${disciplineName}</p>
                  <p class="text-[10px] text-amber-600 font-black uppercase tracking-tighter">${genderName} • ${age} Yrs</p>
              </td>
              <td class="px-8 py-6">
                  <p class="font-bold text-slate-600">${height}</p>
                  <p class="text-xs text-gray-400">${color}</p>
              </td>
              <td class="px-8 py-6">
                  <p class="font-black text-slate-900">$${price}</p>
              </td>
              <td class="px-8 py-6">
                  <p class="font-bold text-slate-600 italic">${stableName}</p>
                  <p class="text-[9px] text-gray-400 uppercase">${stableLocation}</p>
              </td>
              <td class="px-8 py-6 text-right">
                  <div class="flex justify-end space-x-2">
                      <button onclick="openEditModal('${horseJsonString}')"
                              class="w-9 h-9 flex items-center justify-center rounded-xl bg-slate-100 text-slate-400 hover:bg-amber-500 hover:text-white transition">
                          <i class="fas fa-pen-nib"></i>
                      </button>
                      <button onclick="deleteHorse(${horse.id})"
                              class="w-9 h-9 flex items-center justify-center rounded-xl bg-slate-100 text-slate-400 hover:bg-red-500 hover:text-white transition">
                          <i class="fas fa-trash"></i>
                      </button>
                  </div>
              </td>
          </tr>
          `;
        });

        table.innerHTML = html;

    } catch (error) {
        console.error("Error fetching horses:", error);
        document.getElementById('horseTable').innerHTML = `
          <tr><td colspan="6" class="px-8 py-10 text-center text-red-500 font-bold">Failed to load data from server.</td></tr>
      `;
    }
}

window.onload = loadHorses;

