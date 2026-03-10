  const modal = document.getElementById('horseModal');
    const horseForm = document.getElementById('horseForm');
    const modalTitle = document.getElementById('modalTitle');
    const submitBtn = document.getElementById('submitBtn');

    function toggleModal() {
        modal.classList.toggle('hidden');
    }

    function previewImage(event) {
        const reader = new FileReader();
        reader.onload = function () {
            const output = document.getElementById('image-preview');
            const placeholder = document.getElementById('preview-placeholder');
            output.src = reader.result;
            output.classList.remove('hidden');
            placeholder.classList.add('hidden');
        }
        if (event.target.files[0]) reader.readAsDataURL(event.target.files[0]);
    }

    function openCreateModal() {
        horseForm.reset();
        document.querySelector('[name="id"]').value = "";
        document.getElementById('status_id_hidden').value = "1"; // Auto-Available

        modalTitle.innerText = "Register New Steed";
        submitBtn.innerText = "Commit to Registry";
        submitBtn.classList.remove('bg-amber-600');
        submitBtn.classList.add('bg-slate-900');

        // Reset Preview
        document.getElementById('image-preview').classList.add('hidden');
        document.getElementById('preview-placeholder').classList.remove('hidden');

        toggleModal();
    }

    function openEditModal(data) {
        modalTitle.innerText = "Modify Horse Profile";
        submitBtn.innerText = "Update Records";
        submitBtn.classList.remove('bg-slate-900');
        submitBtn.classList.add('bg-amber-600');

        // Populate Form Fields
        Object.keys(data).forEach(key => {
            const input = horseForm.querySelector(`[name="${key}"]`);
            if (input) input.value = data[key];
        });

        toggleModal();
    }

    horseForm.onsubmit = function (e) {
        e.preventDefault();
        const formData = new FormData(horseForm);
        const id = formData.get('id');

        // Check for file existence or use placeholder
        const status = id ? "Updated" : "Created";
        console.log(`${status} horse data:`, Object.fromEntries(formData));

        alert(`Success: Horse profile ${status.toLowerCase()} successfully.`);
        toggleModal();
    };
    function filterHorses() {
        const searchQuery = document.getElementById('horseSearch').value.toLowerCase();
        const breedFilter = document.getElementById('filterBreed').value;
        const statusFilter = document.getElementById('filterStatus').value;

        const rows = document.querySelectorAll('tbody tr');

        rows.forEach(row => {
            // 1. Get Name and Status from the first column
            const nameText = row.querySelector('td:nth-child(1) p').textContent.toLowerCase();
            const statusText = row.querySelector('td:nth-child(1) span').textContent.trim();

            // 2. Get Breed from the second column
            const breedText = row.querySelector('td:nth-child(2) p').textContent;

            // 3. Optional: If you add an ID to the UI (e.g., in a small span),
            // you can grab it here. Otherwise, we search Name + Breed.
            const combinedSearchText = nameText + " " + breedText.toLowerCase();

            // Logic Checks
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