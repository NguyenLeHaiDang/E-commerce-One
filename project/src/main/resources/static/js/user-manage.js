   const modal = document.getElementById('userModal');
   const form = document.getElementById('userForm');

    // Logic for New User
    function openUserModal(role) {
        form.reset();
        document.getElementById('userId').value = "";
        document.getElementById('userRole').value = role;
        document.getElementById('modalTitle').innerText = `New ${role}`;
        document.getElementById('passLabel').innerText = "Password";
        document.getElementById('fPassword').required = true;
        modal.classList.remove('hidden');
    }

    // Logic for Editing User
    function editUser(btn) {
        const data = btn.dataset;
        document.getElementById('userId').value = data.id;
        document.getElementById('userRole').value = data.role;
        document.getElementById('fName').value = data.name;
        document.getElementById('fEmail').value = data.email;
        document.getElementById('fPhone').value = data.phone;

        document.getElementById('modalTitle').innerText = `Edit ${data.role}`;
        document.getElementById('passLabel').innerText = "Password (Leave blank to keep current)";
        document.getElementById('fPassword').required = false;

        modal.classList.remove('hidden');
    }

    function closeModal() {
        modal.classList.add('hidden');
    }

    // Async status toggle
    async function toggleUserStatus(id, isEnabled) {
        try {
            const response = await fetch(`/admin/api/users/${id}/toggle?status=${isEnabled}`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' }
            });
            if (!response.ok) throw new Error("Server Error");
            console.log(`User ${id} updated.`);
        } catch (error) {
            alert("Failed to update status.");
            window.location.reload(); // Revert UI if sync fails
        }
    }
    // Ensure these are in the global scope so HTML onchange can find them
    function filterUsers() {
        const searchInput = document.getElementById('userSearch');
        const roleSelect = document.getElementById('filterRole');
        const statusSelect = document.getElementById('filterStatus');

        // Safety check: exit if elements aren't found yet
        if (!searchInput || !roleSelect || !statusSelect) return;

        const searchQuery = searchInput.value.toLowerCase().trim();
        const roleFilter = roleSelect.value;
        const statusFilter = statusSelect.value;

        const rows = document.querySelectorAll('tbody tr');

        rows.forEach(row => {
            const nameElement = row.querySelector('td:nth-child(1) p.font-black');
            const roleElement = row.querySelector('td:nth-child(2) span');
            const contactElement = row.querySelector('td:nth-child(3)');
            const checkbox = row.querySelector('td:nth-child(4) input[type="checkbox"]');

            if (!nameElement || !roleElement || !checkbox) return;

            const name = nameElement.textContent.toLowerCase();
            const role = roleElement.textContent.trim();
            const contactInfo = contactElement.textContent.toLowerCase();
            const statusValue = checkbox.checked ? 'active' : 'inactive';

            const matchesSearch = name.includes(searchQuery) || contactInfo.includes(searchQuery);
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

    // Attach listeners to checkboxes dynamically
    document.addEventListener('DOMContentLoaded', () => {
        const tableBody = document.querySelector('tbody');
        if (tableBody) {
            tableBody.addEventListener('change', (e) => {
                if (e.target.type === 'checkbox') {
                    filterUsers();
                }
            });
        }
    });
