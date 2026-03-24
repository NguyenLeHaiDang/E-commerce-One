const modal = document.getElementById('horseModal');
const horseForm = document.getElementById('horseForm');
const modalTitle = document.getElementById('modalTitle');
const submitBtn = document.getElementById('submitBtn');

function toggleModal() {
    modal.classList.toggle('hidden');
}

// Mở form Tạo mới (Chỉ nhập chữ)
function openCreateModal() {
    horseForm.reset();
    document.querySelector('[name="id"]').value = "";
    const statusInput = document.querySelector('[name="statusId"]');
    if (statusInput) statusInput.value = "1"; // Auto-Available

    modalTitle.innerText = "Register New Steed";
    submitBtn.innerText = "Commit to Registry";
    submitBtn.classList.remove('bg-amber-600');
    submitBtn.classList.add('bg-slate-900');

    toggleModal();
}

// Mở form Sửa (Chỉ nhập chữ)
function openEditModal(horseDataStr) {
    const horse = JSON.parse(decodeURIComponent(horseDataStr));

    horseForm.querySelector('[name="id"]').value = horse.id || "";
    horseForm.querySelector('[name="name"]').value = horse.name || "";
    horseForm.querySelector('[name="color"]').value = horse.color || "";
    horseForm.querySelector('[name="price"]').value = horse.price || "";

    if (horseForm.querySelector('[name="age"]')) horseForm.querySelector('[name="age"]').value = horse.age || "";
    if (horseForm.querySelector('[name="height"]')) horseForm.querySelector('[name="height"]').value = horse.height || "";
    if (horseForm.querySelector('[name="description"]')) horseForm.querySelector('[name="description"]').value = horse.description || "";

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

// Lưu thông tin ngựa (JSON)
horseForm.onsubmit = async function (e) {
    e.preventDefault();
    const formData = new FormData(horseForm);
    const id = formData.get('id');
    const rawData = Object.fromEntries(formData);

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
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(dataToSend)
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

// =================== IMAGE GALLERY LOGIC ===================

let currentHorseIdForGallery = null;

function openImageModal(horseDataStr) {
    const horse = JSON.parse(decodeURIComponent(horseDataStr));
    currentHorseIdForGallery = horse.id;

    document.getElementById('galleryTitle').innerText = `Gallery: ${horse.name}`;
    clearPreview();

    renderGallery(horse.gallery || []);
    document.getElementById('imageModal').classList.remove('hidden');
}

function closeImageModal() {
    document.getElementById('imageModal').classList.add('hidden');
    currentHorseIdForGallery = null;
    location.reload();
}

function renderGallery(images) {
    const grid = document.getElementById('galleryGrid');
    if (images.length === 0) {
        grid.innerHTML = `<div class="col-span-3 text-center text-gray-400 text-sm font-bold py-8">No images available for this horse.</div>`;
        return;
    }

    let html = '';
    images.forEach(img => {
        html += `
        <div class="relative group rounded-2xl overflow-hidden border border-gray-200 aspect-square bg-white shadow-sm">
            <img src="${img.imageUrl}" class="w-full h-full object-cover">
            <div class="absolute inset-0 bg-slate-900/50 opacity-0 group-hover:opacity-100 transition flex items-center justify-center backdrop-blur-sm">
                <button onclick="deleteImage(${img.id})" class="bg-red-500 text-white w-10 h-10 rounded-full hover:scale-110 transition shadow-lg">
                    <i class="fas fa-trash"></i>
                </button>
            </div>
        </div>`;
    });
    grid.innerHTML = html;
}

// Hàm vẽ ảnh Preview khi vừa chọn file
function previewLocalImage(event) {
    const file = event.target.files[0];
    const container = document.getElementById('uploadPreviewContainer');
    const img = document.getElementById('uploadPreviewImg');

    if (file) {
        // Có thể chặn luôn file to từ lúc chọn
        if (file.size > 5 * 1024 * 1024) {
            alert("File size is too large! Please select an image under 5MB.");
            clearPreview();
            return;
        }
        // Tạo URL ảo để hiển thị file từ máy tính
        img.src = URL.createObjectURL(file);
        container.classList.remove('hidden');
    } else {
        clearPreview();
    }
}

// Hàm dọn dẹp ảnh Preview khi bấm nút X hoặc khi upload xong
function clearPreview() {
    document.getElementById('newImageFile').value = "";
    document.getElementById('uploadPreviewContainer').classList.add('hidden');
    document.getElementById('uploadPreviewImg').src = "#";
}

async function submitNewImage() {
    const fileInput = document.getElementById('newImageFile');
    const file = fileInput.files[0];

    if (!file) {
        alert("Please select an image file first.");
        return;
    }

    if (file.size > 5 * 1024 * 1024) {
        alert("File size is too large! Please select an image under 5MB.");
        fileInput.value = "";
        return;
    }

    const formData = new FormData();
    formData.append('imageFile', file);

    try {
        const response = await fetch(`/api/horses/${currentHorseIdForGallery}/images`, {
            method: 'POST',
            body: formData // Không set header Content-Type
        });

        if (response.ok) {
            alert("Image uploaded successfully!");
            clearPreview();
            closeImageModal();
        } else {
            alert("Failed to upload image. Server error.");
        }
    } catch (err) {
        console.error(err);
        alert("Network error occurred.");
    }
}

async function deleteImage(imageId) {
    if(!confirm("Delete this image permanently?")) return;

    try {
        const response = await fetch(`/api/horses/images/${imageId}`, { method: 'DELETE' });
        if(response.ok) {
            alert("Image deleted.");
            closeImageModal();
        }
    } catch(err) {
        console.error(err);
    }
}

// =================== FILTER & RENDER TABLE LOGIC ===================

function filterHorses() {
    const searchQuery = document.getElementById('horseSearch').value.toLowerCase();
    const breedFilter = document.getElementById('filterBreed').value;
    const statusFilter = document.getElementById('filterStatus').value;

    const rows = document.querySelectorAll('#horseTable tr');

    rows.forEach(row => {
        const nameEl = row.querySelector('td:nth-child(1) p');
        if (!nameEl) return;

        const nameText = nameEl.textContent.toLowerCase();
        const statusText = row.querySelector('td:nth-child(1) span').textContent.trim();
        const breedText = row.querySelector('td:nth-child(2) p').textContent;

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
    fetch(`/api/horses/${id}`, { method: 'DELETE' }).then(() => location.reload());
}

async function loadHorses() {
    try {
        const res = await fetch('/api/horses');
        const horses = await res.json();
        const table = document.getElementById('horseTable');

        if (horses.length === 0) {
            table.innerHTML = `<tr><td colspan="6" class="px-8 py-10 text-center text-gray-400 font-bold">No horses found in the inventory.</td></tr>`;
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
            const typeName = horse.typeName ? horse.typeName : 'N/A';
            const disciplineName = horse.disciplineName ? horse.disciplineName : 'N/A';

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
                      <button onclick="openImageModal('${horseJsonString}')" title="Manage Images"
                              class="w-9 h-9 flex items-center justify-center rounded-xl bg-blue-50 text-blue-500 hover:bg-blue-500 hover:text-white transition">
                          <i class="fas fa-camera"></i>
                      </button>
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
        document.getElementById('horseTable').innerHTML = `<tr><td colspan="6" class="px-8 py-10 text-center text-red-500 font-bold">Failed to load data from server.</td></tr>`;
    }
}

window.onload = loadHorses;