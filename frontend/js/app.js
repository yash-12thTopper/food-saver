const API_BASE = 'http://localhost:8080';

const viewIds = ['home', 'hotelForm', 'ngoForm', 'loginView', 'hotelDash', 'ngoDash'];

let selectedLocation = {
    latitude: null,
    longitude: null
};

document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('[data-role-choice]').forEach(button => {
        button.addEventListener('click', () => chooseRole(button.dataset.roleChoice));
    });

    document.querySelectorAll('[data-view-target]').forEach(button => {
        button.addEventListener('click', () => showView(button.dataset.viewTarget));
    });

    document.getElementById('hotelLocationButton').addEventListener('click', getLocation);
    document.getElementById('logoutButton').addEventListener('click', logout);
    document.getElementById('refreshFoodButton').addEventListener('click', event => {
        loadAvailableFood(event.currentTarget);
    });

    document.getElementById('hotelForm').addEventListener('submit', event => register(event, 'hotel'));
    document.getElementById('ngoForm').addEventListener('submit', event => register(event, 'ngo'));
    document.getElementById('loginView').addEventListener('submit', login);
    document.getElementById('hotelDash').addEventListener('submit', uploadFood);

    restoreSession();
});

function restoreSession() {
    const role = getSessionRole();

    if (role === 'hotel') {
        showView('hotelDash');
        return;
    }

    if (role === 'ngo') {
        showView('ngoDash');
        loadAvailableFood();
        return;
    }

    showView('home');
}

function chooseRole(role) {
    showMessage('');
    showView(role === 'hotel' ? 'hotelForm' : 'ngoForm');
}

async function register(event, role) {
    event.preventDefault();

    const submitButton = event.submitter;
    const payload = role === 'hotel'
        ? {
            name: document.getElementById('hname').value.trim(),
            phone: document.getElementById('hmobile').value.trim(),
            password: document.getElementById('hpass').value,
            role: 'hotel',
            address: document.getElementById('hotelname').value.trim(),
            latitude: selectedLocation.latitude,
            longitude: selectedLocation.longitude
        }
        : {
            name: document.getElementById('ngoname').value.trim(),
            phone: document.getElementById('ngophone').value.trim(),
            password: document.getElementById('ngopass').value,
            role: 'ngo',
            address: document.getElementById('ngoaddress').value.trim(),
            latitude: null,
            longitude: null
        };

    if (!payload.name || !payload.phone || !payload.password || !payload.address) {
        showMessage('Please fill all required registration fields.', 'error');
        return;
    }

    await withButtonLoading(submitButton, 'Creating...', async () => {
        await apiFetch('/users/register', {
            method: 'POST',
            body: payload
        });

        event.target.reset();
        showMessage('Account created. Please log in.', 'success');
        showView('loginView');
    });
}

async function login(event) {
    event.preventDefault();

    const submitButton = event.submitter;
    const payload = {
        phone: document.getElementById('loginPhone').value.trim(),
        password: document.getElementById('loginPassword').value
    };

    await withButtonLoading(submitButton, 'Logging in...', async () => {
        const response = await apiFetch('/users/login', {
            method: 'POST',
            body: payload
        });

        if (String(response.status || '').toLowerCase() !== 'success') {
            showMessage('Invalid phone or password.', 'error');
            return;
        }

        sessionStorage.setItem('userId', response.userId);
        sessionStorage.setItem('role', String(response.role || '').toLowerCase());
        event.target.reset();
        showMessage('Logged in successfully.', 'success');
        restoreSession();
    });
}

async function uploadFood(event) {
    event.preventDefault();

    const donorId = sessionStorage.getItem('userId');
    if (!donorId) {
        showMessage('Please log in before posting food.', 'error');
        showView('loginView');
        return;
    }

    const payload = {
        foodType: document.getElementById('food').value.trim(),
        foodDescription: document.getElementById('foodDescription').value.trim(),
        quantity: document.getElementById('qty').value.trim(),
        pickupDeadline: document.getElementById('time').value.trim(),
        donorId: Number(donorId)
    };

    if (!payload.foodType || !payload.foodDescription || !payload.quantity || !payload.pickupDeadline) {
        showMessage('Please fill all food details.', 'error');
        return;
    }

    await withButtonLoading(event.submitter, 'Submitting...', async () => {
        await apiFetch('/food/add', {
            method: 'POST',
            body: payload
        });

        event.target.reset();
        showMessage('Food post submitted.', 'success');
    });
}

async function loadAvailableFood(triggerButton) {
    const foodList = document.getElementById('foodList');
    foodList.innerHTML = '<div class="empty-state">Loading available food...</div>';

    const load = async () => {
        try {
            const posts = await apiFetch('/food/available');
            renderFoodPosts(Array.isArray(posts) ? posts : []);
        } catch (error) {
            showMessage(error.message, 'error');
            foodList.innerHTML = '<div class="empty-state">Could not load available food.</div>';
        }
    };

    if (triggerButton) {
        await withButtonLoading(triggerButton, 'Refreshing...', load);
        return;
    }

    await load();
}

function renderFoodPosts(posts) {
    const foodList = document.getElementById('foodList');

    if (!posts.length) {
        foodList.innerHTML = '<div class="empty-state">No food available right now.</div>';
        return;
    }

    foodList.innerHTML = '';
    posts.forEach(post => {
        const card = document.createElement('article');
        card.className = 'food-box';
        card.dataset.postId = post.id;

        const title = document.createElement('h4');
        title.textContent = post.foodType || 'Food post';

        const description = document.createElement('p');
        description.textContent = post.foodDescription || 'No description provided.';

        const meta = document.createElement('div');
        meta.className = 'food-meta';
        meta.innerHTML = `
            <div><span>Quantity</span>${escapeHtml(post.quantity || 'Not specified')}</div>
            <div><span>Pickup deadline</span>${escapeHtml(post.pickupDeadline || 'Not specified')}</div>
        `;

        const acceptButton = document.createElement('button');
        acceptButton.type = 'button';
        acceptButton.textContent = 'Accept';
        acceptButton.addEventListener('click', () => acceptFood(post.id, acceptButton));

        card.append(title, description, meta, acceptButton);
        foodList.appendChild(card);
    });
}

async function acceptFood(id, button) {
    await withButtonLoading(button, 'Accepting...', async () => {
        await apiFetch(`/food/accept/${id}`, { method: 'PUT' });
        const card = button.closest('.food-box');
        if (card) {
            card.remove();
        }
        showMessage('Food post accepted.', 'success');

        if (!document.querySelector('.food-box')) {
            document.getElementById('foodList').innerHTML = '<div class="empty-state">No food available right now.</div>';
        }
    });
}

function getLocation() {
    const locationText = document.getElementById('loc');
    const map = document.getElementById('map');

    if (!navigator.geolocation) {
        locationText.textContent = 'Location is not available in this browser.';
        return;
    }

    locationText.textContent = 'Requesting location...';

    navigator.geolocation.getCurrentPosition(position => {
        const lat = position.coords.latitude;
        const lng = position.coords.longitude;
        const text = `${lat.toFixed(6)}, ${lng.toFixed(6)}`;

        selectedLocation = {
            latitude: lat,
            longitude: lng
        };

        locationText.textContent = `Saved location: ${text}`;

        if (!window.google || !google.maps) {
            map.textContent = `Map preview unavailable. Saved location: ${text}`;
            return;
        }

        const mapPreview = new google.maps.Map(map, {
            center: { lat, lng },
            zoom: 15
        });

        new google.maps.Marker({
            position: { lat, lng },
            map: mapPreview
        });
    }, () => {
        locationText.textContent = 'Unable to access location. You can still register without map preview.';
    });
}

async function apiFetch(path, options = {}) {
    const fetchOptions = {
        method: options.method || 'GET',
        headers: {
            'Accept': 'application/json',
            ...(options.body ? { 'Content-Type': 'application/json' } : {})
        }
    };

    if (options.body) {
        fetchOptions.body = JSON.stringify(options.body);
    }

    let response;
    try {
        response = await fetch(`${API_BASE}${path}`, fetchOptions);
    } catch (error) {
        throw new Error('Could not connect to server. Is the backend running?');
    }

    const contentType = response.headers.get('content-type') || '';
    const data = contentType.includes('application/json') ? await response.json() : await response.text();

    if (!response.ok) {
        const message = typeof data === 'string' && data.trim()
            ? data
            : `Request failed with status ${response.status}.`;
        throw new Error(message);
    }

    return data;
}

async function withButtonLoading(button, loadingText, callback) {
    const originalText = button ? button.textContent : '';

    try {
        if (button) {
            button.disabled = true;
            button.textContent = loadingText;
        }
        return await callback();
    } catch (error) {
        showMessage(error.message, 'error');
    } finally {
        if (button) {
            button.disabled = false;
            button.textContent = originalText;
        }
    }
}

function showView(activeId) {
    viewIds.forEach(id => {
        const view = document.getElementById(id);
        if (!view) return;

        view.style.display = id === activeId
            ? (id === 'home' ? 'grid' : 'grid')
            : 'none';
    });

    document.getElementById('logoutButton').hidden = !sessionStorage.getItem('userId');
}

function showMessage(message, type = '') {
    const notification = document.getElementById('notification');
    notification.textContent = message;
    notification.className = `notification ${type}`.trim();
}

function getSessionRole() {
    return String(sessionStorage.getItem('role') || '').toLowerCase();
}

function logout() {
    sessionStorage.clear();
    selectedLocation = {
        latitude: null,
        longitude: null
    };
    showMessage('Logged out.', 'success');
    showView('home');
}

function escapeHtml(value) {
    return String(value)
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}
