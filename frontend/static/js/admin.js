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