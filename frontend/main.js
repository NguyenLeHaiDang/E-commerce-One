document.addEventListener('DOMContentLoaded', () => {
    const horseGrid = document.getElementById('horse-grid');
    const fallbackImage = "https://images.unsplash.com/photo-1534067783941-51c9c23ecefd?auto=format&fit=crop&q=60&w=800";

    const renderHorses = (list) => {
        if (!horseGrid) return;
        horseGrid.innerHTML = '';

        list.forEach(horse => {
            const card = `
                <div class="bg-white rounded-2xl shadow-sm hover:shadow-xl transition-all duration-500 group border border-gray-100 overflow-hidden">
                    <div class="relative h-72">
                        <img src="${horse.image}" 
                             alt="${horse.name}" 
                             onerror="this.src='${fallbackImage}'"
                             class="w-full h-full object-cover group-hover:scale-110 transition duration-700">
                        <span class="absolute top-4 left-4 ${horse.tagClass} text-white text-xs font-bold px-3 py-1 rounded-full uppercase tracking-wider">
                            ${horse.tag}
                        </span>
                    </div>
                    <div class="p-6">
                        <h3 class="text-xl font-bold mb-1 group-hover:text-amber-700 transition">${horse.name}</h3>
                        <p class="text-gray-500 text-sm mb-4 italic">${horse.breed} • ${horse.age} Years Old</p>
                        <div class="flex justify-between items-center border-t border-gray-50 pt-4">
                            <span class="text-lg font-black text-amber-900">${horse.price}</span>
                            <button class="bg-amber-50 text-amber-800 w-10 h-10 rounded-full flex items-center justify-center hover:bg-amber-600 hover:text-white transition duration-300">
                                <i class="fas fa-chevron-right"></i>
                            </button>
                        </div>
                    </div>
                </div>
            `;
            horseGrid.innerHTML += card;
        });
    };

    renderHorses(horses);
});