// Global State
let currentUserId = 1; // Default fallback
let currentUser = null;
let allUsers = [];
let allCatalogMedia = [];
let currentWatchlist = [];
let ratingTargetMediaId = null;
let categoryCtrChartInstance = null;
let interactionsChartInstance = null;
let signInModalInstance = null;

// Initialize on page load
document.addEventListener('DOMContentLoaded', () => {
  const savedId = localStorage.getItem('cinewreck_active_user_id') || localStorage.getItem('cinerec_active_user_id');
  const isSignedIn = (localStorage.getItem('cinewreck_is_signed_in') || localStorage.getItem('cinerec_is_signed_in')) === 'true';
  if (savedId && isSignedIn) {
    currentUserId = parseInt(savedId);
  } else {
    currentUserId = 1;
  }
  updateCurrentUserInfo();
  initApp();
});

async function initApp() {
  await loadUsers();
  await loadUserPreferences();
  await refreshWatchlistData();
  await loadAIBotInsights();
  loadRecommendations();
  loadCatalog();

  // If user has not signed in yet, pop up the sign-in modal gently
  const hasVisited = localStorage.getItem('cinewreck_has_visited') || localStorage.getItem('cinerec_has_visited');
  const isSignedIn = (localStorage.getItem('cinewreck_is_signed_in') || localStorage.getItem('cinerec_is_signed_in')) === 'true';
  if (!hasVisited && !isSignedIn) {
    localStorage.setItem('cinewreck_has_visited', 'true');
    setTimeout(() => {
      openSignInModal();
    }, 600);
  }
}

// Switch between Viewer Feed and Admin Dashboard
function switchDashboard(view) {
  const userView = document.getElementById('userDashboardView');
  const adminView = document.getElementById('adminDashboardView');
  const userBtn = document.getElementById('viewUserBtn');
  const adminBtn = document.getElementById('viewAdminBtn');

  if (view === 'user') {
    userView.style.display = 'block';
    adminView.style.display = 'none';
    userBtn.className = 'pill-toggle-btn active';
    adminBtn.className = 'pill-toggle-btn';
    loadRecommendations();
  } else {
    userView.style.display = 'none';
    adminView.style.display = 'block';
    userBtn.className = 'pill-toggle-btn';
    adminBtn.className = 'pill-toggle-btn active';
    loadAdminData();
  }
}

// Switch sub-tabs (Recommendations vs Catalog)
function switchUserTab(tab) {
  const recsPane = document.getElementById('recsTabPane');
  const catalogPane = document.getElementById('catalogTabPane');
  const recsTabBtn = document.getElementById('recs-tab');
  const catalogTabBtn = document.getElementById('catalog-tab');

  if (tab === 'recs') {
    recsPane.style.display = 'block';
    catalogPane.style.display = 'none';
    recsTabBtn.className = 'minimal-tab-btn active';
    catalogTabBtn.className = 'minimal-tab-btn';
    loadRecommendations();
  } else {
    recsPane.style.display = 'none';
    catalogPane.style.display = 'block';
    recsTabBtn.className = 'minimal-tab-btn';
    catalogTabBtn.className = 'minimal-tab-btn active';
  }
}

function showToast(message) {
  const toastEl = document.getElementById('liveToast');
  const toastMsg = document.getElementById('toastMessage');
  toastMsg.innerHTML = `<i class="fa-solid fa-sparkles me-2" style="color: #ff4d5a;"></i> ${message}`;
  const toast = new bootstrap.Toast(toastEl, { delay: 3200 });
  toast.show();
}

// -------------------------------------------------------------
// USER SIGN IN & PERSONAL PROFILE MANAGEMENT
// -------------------------------------------------------------

async function loadUsers() {
  try {
    const res = await fetch('/api/users');
    allUsers = await res.json();
    updateCurrentUserInfo();
  } catch (err) {
    console.error('Error loading users:', err);
  }
}

function updateCurrentUserInfo() {
  const isSignedIn = (localStorage.getItem('cinewreck_is_signed_in') || localStorage.getItem('cinerec_is_signed_in')) === 'true';
  const savedName = localStorage.getItem('cinewreck_user_name') || localStorage.getItem('cinerec_user_name');
  const savedEmail = localStorage.getItem('cinewreck_user_email') || localStorage.getItem('cinerec_user_email');
  const savedRole = localStorage.getItem('cinewreck_user_role') || localStorage.getItem('cinerec_user_role') || 'ADMIN';

  const nameEl = document.getElementById('userName');
  const emailEl = document.getElementById('userEmail');
  const badgeEl = document.getElementById('userRoleBadge');
  const avatarEl = document.getElementById('userAvatar');
  const signInBtn = document.getElementById('headerSignInBtn');

  if (isSignedIn && savedName && savedEmail) {
    if (nameEl) nameEl.textContent = savedName;
    if (emailEl) emailEl.textContent = savedEmail;
    if (badgeEl) {
      badgeEl.textContent = savedRole;
      badgeEl.style.background = 'rgba(229, 9, 20, 0.25)';
      badgeEl.style.color = '#ff6b76';
      badgeEl.style.border = '1px solid rgba(229, 9, 20, 0.5)';
    }
    if (avatarEl) {
      avatarEl.src = `https://ui-avatars.com/api/?name=${encodeURIComponent(savedName)}&background=e50914&color=fff&bold=true`;
    }
    if (signInBtn) {
      signInBtn.innerHTML = `<i class="fa-solid fa-user-check me-1"></i> Switch Profile`;
      signInBtn.className = 'btn btn-sm btn-outline-danger rounded-pill px-3';
    }
    currentUser = allUsers.find(u => u.id == currentUserId) || {
      id: currentUserId,
      name: savedName,
      email: savedEmail,
      role: savedRole
    };
  } else {
    // Guest state before signing in
    if (nameEl) nameEl.textContent = 'Welcome, Cinema Lover';
    if (emailEl) emailEl.textContent = 'Sign in to customize your private watchlist & recommendations';
    if (badgeEl) {
      badgeEl.textContent = 'GUEST';
      badgeEl.style.background = 'rgba(255, 255, 255, 0.1)';
      badgeEl.style.color = '#bbb';
      badgeEl.style.border = '1px solid rgba(255, 255, 255, 0.2)';
    }
    if (avatarEl) {
      avatarEl.src = 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150';
    }
    if (signInBtn) {
      signInBtn.innerHTML = `<i class="fa-solid fa-arrow-right-to-bracket me-1"></i> Sign In`;
      signInBtn.className = 'btn btn-sm btn-danger rounded-pill px-3';
    }
    currentUser = allUsers.find(u => u.id == currentUserId) || allUsers[0];
  }
}

function openSignInModal() {
  const modalEl = document.getElementById('signInModal');
  if (modalEl) {
    if (!signInModalInstance) {
      signInModalInstance = new bootstrap.Modal(modalEl);
    }
    const savedName = localStorage.getItem('cinewreck_user_name') || localStorage.getItem('cinerec_user_name');
    const savedEmail = localStorage.getItem('cinewreck_user_email') || localStorage.getItem('cinerec_user_email');
    if (savedName && document.getElementById('signInFullName')) {
      document.getElementById('signInFullName').value = savedName;
    }
    if (savedEmail && document.getElementById('signInEmail')) {
      document.getElementById('signInEmail').value = savedEmail;
    }
    signInModalInstance.show();
  }
}

async function handleUserSignIn(e) {
  e.preventDefault();
  const name = document.getElementById('signInFullName').value.trim();
  const email = document.getElementById('signInEmail').value.trim();

  if (!email) {
    showToast('Please enter your Email ID.');
    return;
  }

  try {
    const res = await fetch('/api/auth/signin', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name: name, email: email })
    });
    const data = await res.json();

    if (data.success && data.user) {
      currentUserId = data.user.id;
      currentUser = data.user;

      // Save user details to localStorage so they persist across sessions and reloads
      localStorage.setItem('cinewreck_active_user_id', currentUserId);
      localStorage.setItem('cinewreck_is_signed_in', 'true');
      localStorage.setItem('cinewreck_user_name', data.user.name);
      localStorage.setItem('cinewreck_user_email', data.user.email);
      localStorage.setItem('cinewreck_user_role', data.user.role || 'ADMIN');
      localStorage.setItem('cinewreck_has_visited', 'true');

      // Instantly update the user area with the entered details
      updateCurrentUserInfo();

      if (signInModalInstance) {
        signInModalInstance.hide();
      }

      await loadUsers();
      await loadUserPreferences();
      await refreshWatchlistData();
      await loadAIBotInsights();
      loadRecommendations();
      showToast(`Welcome ${data.user.name}! Your profile is active.`);
    } else {
      showToast(data.error || 'Failed to sign in.');
    }
  } catch (err) {
    showToast('Sign in error: ' + err.message);
  }
}

// -------------------------------------------------------------
// TOP ONBOARDING PREFERENCE DROPDOWNS
// -------------------------------------------------------------

async function loadUserPreferences() {
  try {
    const res = await fetch(`/api/users/${currentUserId}/preferences`);
    const pref = await res.json();

    // Set dropdown values from user preferences
    if (pref) {
      document.getElementById('prefMediaType').value = pref.preferredMediaType || 'ALL';
      document.getElementById('prefGenre').value = (pref.preferredCategories && pref.preferredCategories.length > 0) ? pref.preferredCategories[0] : 'ALL';
      document.getElementById('prefEra').value = (pref.preferredEras && pref.preferredEras.length > 0) ? pref.preferredEras[0] : 'ALL';
      document.getElementById('prefCountry').value = (pref.preferredCountries && pref.preferredCountries.length > 0) ? pref.preferredCountries[0] : 'ALL';
      document.getElementById('prefLanguage').value = (pref.preferredLanguages && pref.preferredLanguages.length > 0) ? pref.preferredLanguages[0] : 'ALL';
      document.getElementById('prefDuration').value = pref.preferredDuration || 'ANY';
      const minRat = (pref.minRating !== null && pref.minRating !== undefined) ? String(pref.minRating) : '0';
      if (document.getElementById('prefMinRating')) {
        document.getElementById('prefMinRating').value = minRat;
      }

      const summary = document.getElementById('userPreferencesSummary');
      const details = [];
      if (pref.preferredMediaType && pref.preferredMediaType !== 'ALL') details.push(pref.preferredMediaType.replace('_', ' '));
      if (pref.preferredCategories && pref.preferredCategories.length > 0) details.push(pref.preferredCategories.join(', '));
      if (pref.preferredEras && pref.preferredEras.length > 0) details.push(pref.preferredEras.join(', '));
      if (pref.minRating && pref.minRating > 0) details.push(`IMDb ${pref.minRating.toFixed(1)}+`);
      
      summary.innerHTML = details.length > 0 
        ? `<span style="color: var(--pastel-lavender-text); font-weight: 500;">Taste: ${details.join(' · ')}</span>`
        : `<span>Fresh Taste Profile (exploring genres & eras)</span>`;
    }
  } catch (err) {
    console.error('Error loading preferences:', err);
  }
}

async function applyOnboardingPreferences(e) {
  e.preventDefault();

  const mediaType = document.getElementById('prefMediaType').value;
  const genre = document.getElementById('prefGenre').value;
  const era = document.getElementById('prefEra').value;
  const country = document.getElementById('prefCountry').value;
  const language = document.getElementById('prefLanguage').value;
  const duration = document.getElementById('prefDuration').value;
  const minRating = parseFloat(document.getElementById('prefMinRating').value) || 0;

  const payload = {
    userId: currentUserId,
    preferredMediaType: mediaType,
    preferredCategories: genre !== 'ALL' ? [genre] : [],
    preferredEras: era !== 'ALL' ? [era] : [],
    preferredCountries: country !== 'ALL' ? [country] : [],
    preferredLanguages: language !== 'ALL' ? [language] : [],
    preferredDuration: duration,
    minRating: minRating
  };

  try {
    const res = await fetch(`/api/users/${currentUserId}/preferences`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    const data = await res.json();
    if (data.success) {
      showToast('Preferences applied! Recommendations updated.');
      await loadUserPreferences();
      await loadAIBotInsights();
      loadRecommendations();
    }
  } catch (err) {
    showToast('Failed to update preferences: ' + err.message);
  }
}

function resetPreferences() {
  document.getElementById('prefMediaType').value = 'ALL';
  document.getElementById('prefGenre').value = 'ALL';
  document.getElementById('prefEra').value = 'ALL';
  document.getElementById('prefCountry').value = 'ALL';
  document.getElementById('prefLanguage').value = 'ALL';
  document.getElementById('prefDuration').value = 'ANY';
  if (document.getElementById('prefMinRating')) {
    document.getElementById('prefMinRating').value = '0';
  }
  document.getElementById('onboardingPreferenceForm').dispatchEvent(new Event('submit'));
}

// -------------------------------------------------------------
// AI AGENT / BOT CONCIERGE INSIGHTS
// -------------------------------------------------------------

async function loadAIBotInsights() {
  try {
    const res = await fetch(`/api/users/${currentUserId}/ai-bot`);
    const data = await res.json();

    const botBox = document.getElementById('aiBotMessageText');
    if (data && data.botMessage) {
      // Parse basic bold markdown
      botBox.innerHTML = data.botMessage.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>');
    }
  } catch (err) {
    console.error('Error loading bot insights:', err);
  }
}

// -------------------------------------------------------------
// WATCHLIST MANAGEMENT
// -------------------------------------------------------------

async function refreshWatchlistData() {
  try {
    const res = await fetch(`/api/users/${currentUserId}/watchlist`);
    currentWatchlist = await res.json();

    const count = currentWatchlist.length;
    document.getElementById('userWatchlistCount').textContent = count;
    document.getElementById('modalWatchlistCount').textContent = `${count} title${count === 1 ? '' : 's'}`;

    renderWatchlistModalItems();
  } catch (err) {
    console.error('Error refreshing watchlist:', err);
  }
}

async function toggleWatchlist(mediaId, title) {
  const isInWatchlist = currentWatchlist.some(w => w.mediaItem && w.mediaItem.id === mediaId);

  try {
    if (isInWatchlist) {
      // Remove from watchlist
      const res = await fetch(`/api/users/${currentUserId}/watchlist/${mediaId}`, { method: 'DELETE' });
      const data = await res.json();
      showToast(`Removed '${title}' from Watchlist`);
    } else {
      // Add to watchlist
      const res = await fetch(`/api/users/${currentUserId}/watchlist/${mediaId}`, { method: 'POST' });
      const data = await res.json();
      showToast(`Added '${title}' to Watchlist! AI will prioritize related directors & cast.`);
    }

    await refreshWatchlistData();
    await loadAIBotInsights();
    loadRecommendations();
  } catch (err) {
    console.error('Error toggling watchlist:', err);
  }
}

async function toggleWatchedStatus(mediaId) {
  try {
    const res = await fetch(`/api/users/${currentUserId}/watchlist/${mediaId}/watched`, { method: 'PUT' });
    const data = await res.json();
    showToast(data.message);
    await refreshWatchlistData();
    loadRecommendations();
  } catch (err) {
    console.error('Error toggling watched status:', err);
  }
}

function openWatchlistModal() {
  renderWatchlistModalItems();
  const modal = new bootstrap.Modal(document.getElementById('watchlistModal'));
  modal.show();
}

function renderWatchlistModalItems() {
  const listEl = document.getElementById('watchlistModalList');
  if (!currentWatchlist || currentWatchlist.length === 0) {
    listEl.innerHTML = `
      <div class="col-12 text-center py-4 text-secondary small">
        <i class="fa-regular fa-bookmark fs-3 text-muted mb-2 d-block"></i>
        Your watchlist is currently empty. Click "+ Watchlist" on any title below to train the AI!
      </div>`;
    return;
  }

  listEl.innerHTML = currentWatchlist.map(w => {
    const m = w.mediaItem;
    if (!m) return '';
    const isWatched = Boolean(w.isWatched);

    return `
      <div class="col">
        <div class="minimal-card p-3 d-flex gap-3 align-items-center h-100">
          <img src="${m.imageUrl}" alt="${m.title}" style="width: 54px; height: 75px; object-fit: cover; border-radius: 8px;">
          <div class="flex-grow-1 overflow-hidden">
            <div class="d-flex justify-content-between align-items-center mb-1">
              <span class="badge" style="background: rgba(229, 9, 20, 0.2); color: #ff8a95; border: 1px solid rgba(229, 9, 20, 0.4); font-size: 0.68rem;">
                ${m.mediaType === 'MOVIE' ? 'Movie' : 'Series'}
              </span>
              <span class="small text-secondary" style="font-size: 0.72rem;">${m.releaseYear}</span>
            </div>
            <h6 class="fw-semibold text-truncate mb-1" style="font-size: 0.88rem;">${m.title}</h6>
            <div class="text-secondary small text-truncate mb-2" style="font-size: 0.75rem;">
              Dir: ${m.director || 'N/A'}
            </div>
            <div class="d-flex gap-2">
              <button class="btn btn-sm ${isWatched ? 'btn-success' : 'btn-outline-secondary'} rounded-pill" style="font-size: 0.7rem; padding: 2px 8px;" onclick="toggleWatchedStatus(${m.id})">
                ${isWatched ? '<i class="fa-solid fa-check me-1"></i> Watched' : 'Mark Watched'}
              </button>
              <button class="btn btn-sm btn-outline-danger rounded-pill" style="font-size: 0.7rem; padding: 2px 8px;" onclick="toggleWatchlist(${m.id}, '${escapeQuotes(m.title)}')">
                Remove
              </button>
            </div>
          </div>
        </div>
      </div>
    `;
  }).join('');
}

// -------------------------------------------------------------
// PERSONALIZED RECOMMENDATIONS FEED
// -------------------------------------------------------------

async function loadRecommendations() {
  const container = document.getElementById('recommendationsSectionContent') || document.getElementById('recommendationsGrid');
  if (!container) return;

  container.innerHTML = `
    <div class="col-12 text-center py-5">
      <div class="spinner-border spinner-border-sm text-danger" role="status"></div>
      <p class="text-secondary small mt-2"><i class="fa-solid fa-brain me-1 text-danger"></i> Analyzing watchlist directors, actors, genres, and storylines...</p>
    </div>`;

  try {
    const titleEl = document.getElementById('recsSectionTitle');
    const subEl = document.getElementById('recsSectionSubtitle');

    const watchlistItems = (currentWatchlist || []).map(w => w.mediaItem).filter(Boolean);
    const hasWatchlist = watchlistItems.length > 0;

    if (hasWatchlist) {
      if (titleEl) titleEl.innerHTML = `<i class="fa-solid fa-sparkles me-2" style="color: var(--red-primary);"></i>Personalized For You · Watchlist Analyzed`;
      if (subEl) subEl.textContent = `Deep multi-factor analysis across ${watchlistItems.length} title${watchlistItems.length > 1 ? 's' : ''} in your watchlist (Directors, Cast, Genres, and Storylines).`;
    } else {
      if (titleEl) titleEl.innerHTML = `<i class="fa-solid fa-sparkles me-2" style="color: var(--red-primary);"></i>Discover &amp; Curate Your Taste`;
      if (subEl) subEl.textContent = 'Add any movie or series to your watchlist to unlock custom sliding recommendation carousels.';
    }

    // Fetch deep recommendations from backend
    const res = await fetch(`/api/users/${currentUserId}/recommendations?limit=35`);
    const recs = await res.json();

    if (!hasWatchlist) {
      // EMPTY WATCHLIST STATE: Banner + 2 Seed Sliding Carousels
      const movieSeeds = (recs || []).filter(r => r.mediaType === 'MOVIE').slice(0, 10);
      const seriesSeeds = (recs || []).filter(r => r.mediaType === 'WEB_SERIES').slice(0, 10);

      container.innerHTML = `
        <!-- Empty Watchlist Prompt Banner -->
        <div class="minimal-card p-4 mb-4 text-center" style="background: linear-gradient(135deg, rgba(38, 5, 11, 0.7) 0%, rgba(14, 4, 7, 0.85) 100%); border: 1px solid rgba(229, 9, 20, 0.35);">
          <div class="mb-3">
            <span class="badge rounded-pill p-3" style="background: rgba(229, 9, 20, 0.2); border: 1px solid rgba(229, 9, 20, 0.5); color: #ff6b76; font-size: 1.4rem;">
              <i class="fa-solid fa-film"></i>
            </span>
          </div>
          <h5 class="fw-bold text-light mb-2">Your Personal Watchlist is Ready to Be Trained</h5>
          <p class="text-secondary small mb-3" style="max-width: 600px; margin: 0 auto; line-height: 1.5;">
            CineWreck AI uses a multi-factor recommendation engine that deeply inspects <strong>Directors</strong>, <strong>Star Cast</strong>, <strong>Genres</strong>, and <strong>Storyline Themes</strong> from everything you save. Click <strong>+ Watchlist</strong> on any title below to unlock your custom sliding carousels!
          </p>
          <div class="d-flex justify-content-center gap-2">
            <button class="btn btn-sm btn-danger px-4 py-2 rounded-pill fw-semibold" onclick="switchUserTab('catalog')">
              <i class="fa-solid fa-clapperboard me-1"></i> Browse Full Catalog
            </button>
          </div>
        </div>

        <!-- Seed Carousel 1: Trending Masterpieces -->
        ${renderSlidingSection(
          'slider-seed-movies',
          'fa-solid fa-fire',
          'Trending Cinema Masterpieces',
          'Critically acclaimed cinema across sci-fi, drama, and thrillers. Click "+ Watchlist" to anchor your taste!',
          movieSeeds.length > 0 ? movieSeeds : (recs || []).slice(0, 8)
        )}

        <!-- Seed Carousel 2: Binge-Worthy Series -->
        ${renderSlidingSection(
          'slider-seed-series',
          'fa-solid fa-tv',
          'Acclaimed Web Series',
          'High-stakes episodic dramas and binge-worthy mysteries to jumpstart your recommendations.',
          seriesSeeds.length > 0 ? seriesSeeds : (recs || []).slice(8, 16)
        )}
      `;
      return;
    }

    // -----------------------------------------------------------
    // DEEP WATCHLIST ANALYSIS (DIRECTOR, ACTOR, GENRE, STORYLINE)
    // -----------------------------------------------------------
    const wlDirectors = new Set();
    const wlActors = new Set();
    const wlGenres = new Set();
    const wlStoryWords = new Set();
    const wlTitles = watchlistItems.map(m => m.title);

    const stopwords = new Set([
      'a','about','above','after','again','all','an','and','any','are','as','at','be','because','been',
      'before','being','between','both','but','by','could','did','do','does','doing','down','during','each',
      'few','for','from','further','had','has','have','having','he','her','here','hers','herself','him','himself',
      'his','how','i','if','in','into','is','it','its','itself','just','me','more','most','my','myself','no',
      'nor','not','of','off','on','once','only','or','other','ought','our','ours','out','over','own','same',
      'she','should','so','some','such','than','that','the','their','theirs','them','themselves','then','there',
      'these','they','this','those','through','to','too','under','until','up','very','was','we','were','what',
      'when','where','which','while','who','whom','why','with','would','you','your','yours','film','movie','series'
    ]);

    watchlistItems.forEach(m => {
      if (m.director && m.director.trim()) wlDirectors.add(m.director.trim());
      if (m.cast && Array.isArray(m.cast)) {
        m.cast.forEach(a => { if (a && a.trim()) wlActors.add(a.trim()); });
      }
      if (m.genres && Array.isArray(m.genres)) {
        m.genres.forEach(g => { if (g && g.trim()) wlGenres.add(g.trim()); });
      }
      if (m.description) {
        m.description.toLowerCase().split(/\W+/).forEach(w => {
          if (w.length > 3 && !stopwords.has(w)) wlStoryWords.add(w);
        });
      }
    });

    const directorsArr = Array.from(wlDirectors).slice(0, 3);
    const actorsArr = Array.from(wlActors).slice(0, 4);
    const genresArr = Array.from(wlGenres).slice(0, 4);
    const storyThemesArr = Array.from(wlStoryWords).slice(0, 6);

    // Watchlist DNA Summary Bar HTML
    const dnaHtml = `
      <div class="watchlist-dna-card p-3 p-md-4 mb-4">
        <div class="d-flex align-items-center justify-content-between flex-wrap gap-2 mb-3">
          <div class="d-flex align-items-center gap-2">
            <span class="badge rounded-pill px-3 py-2" style="background: var(--red-gradient-btn); color: #fff; font-size: 0.8rem; box-shadow: 0 4px 12px rgba(229, 9, 20, 0.4);">
              <i class="fa-solid fa-brain me-1"></i> Watchlist AI DNA
            </span>
            <span class="small text-secondary">
              Analyzed <strong>${watchlistItems.length}</strong> title${watchlistItems.length > 1 ? 's' : ''} in your watchlist (${wlTitles.slice(0, 3).join(', ')}${wlTitles.length > 3 ? '...' : ''}):
            </span>
          </div>
          <span class="small text-secondary" style="font-size: 0.74rem;">
            <i class="fa-solid fa-circle-check me-1" style="color: #34d399;"></i> Real-time multi-factor matching active
          </span>
        </div>

        <div class="d-flex flex-wrap gap-2 align-items-center">
          ${directorsArr.length > 0 ? `
            <div class="dna-chip">
              <i class="fa-solid fa-clapperboard me-1" style="color: #ff4d5a;"></i>
              <strong>Directors:</strong>&nbsp;${directorsArr.join(', ')}
            </div>` : ''}

          ${actorsArr.length > 0 ? `
            <div class="dna-chip">
              <i class="fa-solid fa-masks-theater me-1" style="color: #fbbf24;"></i>
              <strong>Cast:</strong>&nbsp;${actorsArr.join(', ')}
            </div>` : ''}

          ${genresArr.length > 0 ? `
            <div class="dna-chip">
              <i class="fa-solid fa-film me-1" style="color: #38bdf8;"></i>
              <strong>Genres:</strong>&nbsp;${genresArr.join(', ')}
            </div>` : ''}

          ${storyThemesArr.length > 0 ? `
            <div class="dna-chip">
              <i class="fa-solid fa-book-open me-1" style="color: #a78bfa;"></i>
              <strong>Storyline Themes:</strong>&nbsp;${storyThemesArr.join(', ')}
            </div>` : ''}
        </div>
      </div>
    `;

    // -----------------------------------------------------------
    // PARTITION RECOMMENDATIONS INTO SLIDING COLUMNS
    // -----------------------------------------------------------
    
    // Category 1: Director & Cast Synergy
    const dirCastMatches = [];
    // Category 2: Storyline & Narrative Synergy
    const storylineMatches = [];
    // Category 3: Genre & Style Synergy
    const genreMatches = [];
    // Category 4: Top Overall Picks
    const topOverall = (recs || []).slice(0, 12);

    (recs || []).forEach(item => {
      const isDirMatch = item.director && wlDirectors.has(item.director);
      const isCastMatch = (item.cast || []).some(a => wlActors.has(a));
      const isStoryMatch = (item.reason || '').toLowerCase().includes('storyline') ||
        (item.description || '').toLowerCase().split(/\W+/).some(w => w.length > 3 && !stopwords.has(w) && wlStoryWords.has(w));
      const isGenreMatch = (item.genres || []).some(g => wlGenres.has(g));

      if (isDirMatch || isCastMatch) {
        dirCastMatches.push(item);
      } else if (isStoryMatch) {
        storylineMatches.push(item);
      } else if (isGenreMatch) {
        genreMatches.push(item);
      }
    });

    // Fallbacks if some categories have fewer items so carousels are always rich
    const dirCastRow = dirCastMatches.length >= 3 ? dirCastMatches : (recs || []).slice(0, 8);
    const storylineRow = storylineMatches.length >= 3 ? storylineMatches : (recs || []).slice(4, 12);
    const genreRow = genreMatches.length >= 3 ? genreMatches : (recs || []).slice(8, 16);

    const primaryDirector = directorsArr[0] || 'acclaimed auteurs';
    const primaryGenre = genresArr[0] || 'your favorite style';

    container.innerHTML = `
      ${dnaHtml}

      <!-- Sliding Column 1: Director & Cast Synergy -->
      ${renderSlidingSection(
        'slider-director-cast',
        'fa-solid fa-clapperboard',
        `Director &amp; Star Cast Synergy · ${primaryDirector}`,
        `Recommendations sharing the visionary direction of ${primaryDirector} and stars from your watchlist.`,
        dirCastRow
      )}

      <!-- Sliding Column 2: Storyline & Narrative Matches -->
      ${renderSlidingSection(
        'slider-storyline',
        'fa-solid fa-book-open',
        'Storyline &amp; Narrative Echoes',
        `Plot twists, deep thematic motifs, and narrative styles matching ${wlTitles.slice(0, 2).join(' & ')}.`,
        storylineRow
      )}

      <!-- Sliding Column 3: Genre & Stylistic Synergy -->
      ${renderSlidingSection(
        'slider-genre',
        'fa-solid fa-film',
        `Genre &amp; Stylistic Synergy · ${primaryGenre}`,
        `High-impact ${primaryGenre} cinema and series tailored to the atmosphere of your watchlist.`,
        genreRow
      )}

      <!-- Sliding Column 4: Top Overall AI Picks -->
      ${renderSlidingSection(
        'slider-top-overall',
        'fa-solid fa-bolt',
        'Top Hybrid AI Picks',
        'The highest combined match scores across Directors, Actors, Genres, and Storylines.',
        topOverall
      )}
    `;

  } catch (err) {
    container.innerHTML = `<div class="col-12 text-danger small">Error loading sliding recommendations: ${err.message}</div>`;
  }
}

function renderSlidingSection(sliderId, icon, title, subtitle, items) {
  if (!items || items.length === 0) return '';
  return `
    <div class="slider-section">
      <div class="slider-header-row">
        <div>
          <h6 class="slider-title"><i class="${icon}" style="color: var(--red-primary);"></i> ${title}</h6>
          <p class="slider-subtitle">${subtitle}</p>
        </div>
        <div class="slider-controls">
          <button class="slider-btn" onclick="slideRow('${sliderId}', -380)" title="Scroll Left" aria-label="Scroll Left">
            <i class="fa-solid fa-chevron-left"></i>
          </button>
          <button class="slider-btn" onclick="slideRow('${sliderId}', 380)" title="Scroll Right" aria-label="Scroll Right">
            <i class="fa-solid fa-chevron-right"></i>
          </button>
        </div>
      </div>
      <div class="sliding-row-wrapper">
        <div class="sliding-row" id="${sliderId}">
          ${items.map(renderRecommendationCard).join('')}
        </div>
      </div>
    </div>
  `;
}

function slideRow(sliderId, offset) {
  const el = document.getElementById(sliderId);
  if (el) {
    el.scrollBy({ left: offset, behavior: 'smooth' });
  }
}

function renderRecommendationCard(item) {
  const inWl = Boolean(item.inWatchlist);
  const isSeries = item.mediaType === 'WEB_SERIES';
  const castSnippet = (item.cast || []).slice(0, 2).join(', ');
  const posterUrl = item.imageUrl || 'https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=500';
  const imdbBadgeHtml = item.imdbUrl
    ? `<a href="${item.imdbUrl}" target="_blank" rel="noopener noreferrer" class="imdb-badge" title="View on IMDb"><i class="fa-brands fa-imdb"></i> ${item.rating.toFixed(1)}</a>`
    : `<span class="small fw-semibold" style="color: #d97706;"><i class="fa-solid fa-star"></i> ${item.rating.toFixed(1)}</span>`;

  return `
    <div class="sliding-card">
      <div class="rec-card h-100">
        <div class="rec-img-wrapper" style="height: 195px;">
          <img src="${posterUrl}" alt="${item.title}" onerror="this.onerror=null;this.src='https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=500';">
          <div class="pastel-match-badge">
            <i class="fa-solid fa-bolt me-1" style="color: #ffcc00;"></i>${item.matchScore}% Match
          </div>
          <span class="pastel-algo-badge">
            ${isSeries ? 'Series' : 'Movie'} · ${item.releaseYear || ''}
          </span>
        </div>
        
        <div class="p-3 d-flex flex-column justify-content-between flex-grow-1">
          <div>
            <div class="d-flex justify-content-between align-items-center mb-1">
              <span class="small text-secondary" style="font-size: 0.72rem;">${item.category} · ${item.duration}</span>
              ${imdbBadgeHtml}
            </div>
            <h6 class="fw-semibold text-truncate mb-1" title="${item.title}" style="font-size: 0.92rem;">${item.title}</h6>
            
            <!-- Director & Cast -->
            <div class="small text-secondary text-truncate mb-1" style="font-size: 0.74rem;">
              <strong>Dir:</strong> ${item.director || 'N/A'} ${castSnippet ? `| <strong>Cast:</strong> ${castSnippet}` : ''}
            </div>

            <p class="text-secondary small mb-2 text-truncate-2" style="font-size: 0.74rem; line-height: 1.35;" title="${escapeQuotes(item.description)}">${item.description}</p>
            
            <!-- Explainable AI Reason -->
            <div class="pastel-reason-box mb-2" style="font-size: 0.74rem; padding: 6px 10px;">
              <i class="fa-solid fa-robot me-1" style="color: #ff4d5a;"></i> ${item.reason}
            </div>

            <!-- Genre Tags -->
            <div class="d-flex flex-wrap gap-1 mb-2">
              ${(item.genres || []).slice(0, 2).map(g => `<span class="pastel-tag" style="font-size: 0.68rem; padding: 1px 6px;">${g}</span>`).join('')}
              <span class="pastel-tag" style="font-size: 0.68rem; padding: 1px 6px;">${item.country}</span>
            </div>
          </div>

          <!-- Action Buttons -->
          <div class="d-flex gap-2 pt-2 border-top" style="border-color: rgba(255,255,255,0.08) !important;">
            <button class="btn-sm flex-fill ${inWl ? 'btn-pastel-buy' : 'btn-pastel-primary'}" onclick="toggleWatchlist(${item.productId}, '${escapeQuotes(item.title)}')">
              <i class="fa-solid ${inWl ? 'fa-check' : 'fa-plus'} me-1"></i> ${inWl ? 'In Watchlist' : '+ Watchlist'}
            </button>
            <button class="btn-pastel-rate btn-sm" onclick="openRatingModal(${item.productId}, '${escapeQuotes(item.title)}')" title="Rate Title">
              <i class="fa-regular fa-star"></i>
            </button>
            <button class="btn-pastel-view btn-sm" onclick="recordInteraction(${item.productId}, 'CLICK')" title="View Details">
              <i class="fa-solid fa-circle-info"></i>
            </button>
          </div>

        </div>
      </div>
    </div>
  `;
}

function escapeQuotes(str) {
  return (str || '').replace(/'/g, "\\'").replace(/"/g, '&quot;');
}

// -------------------------------------------------------------
// USER INTERACTION TRACKING
// -------------------------------------------------------------

async function recordInteraction(productId, type, ratingValue = null) {
  try {
    const payload = {
      userId: currentUserId,
      productId: productId,
      interactionType: type,
      ratingValue: ratingValue
    };

    const res = await fetch('/api/interactions', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    const data = await res.json();
    if (data.success) {
      const typeLabel = type === 'CLICK' ? 'Title details logged' : type === 'WATCHED' ? 'Marked as watched' : 'Review submitted';
      showToast(`${typeLabel}`);
      loadRecommendations();
    }
  } catch (err) {
    console.error('Error recording interaction:', err);
  }
}

function openRatingModal(productId, productTitle) {
  ratingTargetMediaId = productId;
  document.getElementById('ratingProductTitle').textContent = productTitle;
  const modal = new bootstrap.Modal(document.getElementById('ratingModal'));
  modal.show();
}

function submitRating(rating) {
  if (ratingTargetMediaId) {
    recordInteraction(ratingTargetMediaId, 'RATING', rating);
    const modalEl = document.getElementById('ratingModal');
    const modal = bootstrap.Modal.getInstance(modalEl);
    if (modal) modal.hide();
  }
}

// -------------------------------------------------------------
// CINEMA LIBRARY & CATALOG BROWSER
// -------------------------------------------------------------

async function loadCatalog() {
  try {
    const res = await fetch('/api/products');
    allCatalogMedia = await res.json();
    
    const countBadge = document.getElementById('catalogTotalBadge');
    if (countBadge) {
      countBadge.textContent = `${allCatalogMedia.length} Titles`;
    }

    renderCatalog(allCatalogMedia);
  } catch (err) {
    console.error('Error loading catalog:', err);
  }
}

function onCatalogSearchKeyup(event) {
  if (event.key === 'Enter') {
    searchGlobalTmdb();
  } else {
    filterCatalog();
  }
}

function filterCatalog() {
  const minRating = parseFloat(document.getElementById('catalogRatingFilter')?.value || '0') || 0;
  const genre = document.getElementById('catalogCategoryFilter').value;
  const search = document.getElementById('catalogSearchInput').value.toLowerCase().trim();

  let filtered = allCatalogMedia;
  if (minRating > 0) {
    filtered = filtered.filter(m => m.rating && m.rating >= minRating);
  }
  if (genre !== 'ALL') {
    filtered = filtered.filter(m => (m.genres || []).some(g => g.toLowerCase() === genre.toLowerCase()));
  }
  if (search) {
    filtered = filtered.filter(m =>
      m.title.toLowerCase().includes(search) ||
      (m.director && m.director.toLowerCase().includes(search)) ||
      (m.cast && m.cast.some(c => c.toLowerCase().includes(search))) ||
      (m.description && m.description.toLowerCase().includes(search))
    );
  }

  const grid = document.getElementById('catalogGrid');
  if (!filtered || filtered.length === 0) {
    grid.innerHTML = `
      <div class="col-12 text-center py-5">
        <p class="text-secondary small mb-2">No local titles matching "${escapeQuotes(search)}".</p>
        <button class="btn btn-sm btn-pastel-primary" onclick="searchGlobalTmdb()">
          <i class="fa-solid fa-earth-americas me-1"></i> Search Global Web Database for "${escapeQuotes(search)}"
        </button>
      </div>`;
    return;
  }

  renderCatalog(filtered);
}

function renderCatalog(mediaList) {
  const grid = document.getElementById('catalogGrid');
  if (!mediaList || mediaList.length === 0) {
    grid.innerHTML = '<div class="col-12 text-center py-4 text-secondary small">No titles match your filter.</div>';
    return;
  }

  grid.innerHTML = mediaList.map(m => {
    const inWl = currentWatchlist.some(w => w.mediaItem && w.mediaItem.id === m.id);
    const isSeries = m.mediaType === 'WEB_SERIES';
    const imdbBadgeHtml = m.imdbUrl
      ? `<a href="${m.imdbUrl}" target="_blank" rel="noopener noreferrer" class="imdb-badge" title="View on IMDb"><i class="fa-brands fa-imdb"></i> ${m.rating.toFixed(1)}</a>`
      : `<span class="small" style="color: #d97706;"><i class="fa-solid fa-star"></i> ${m.rating.toFixed(1)}</span>`;

    return `
      <div class="col">
        <div class="rec-card">
          <div style="height: 160px; overflow: hidden; background: var(--surface-subtle); position: relative;">
            <img src="${m.imageUrl}" alt="${m.title}" onerror="this.onerror=null;this.src='https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=500';" style="width: 100%; height: 100%; object-fit: cover;">
            <span class="pastel-algo-badge" style="top: 8px; left: 8px;">
              ${isSeries ? 'Series' : 'Movie'} · ${m.releaseYear}
            </span>
          </div>
          <div class="p-3 d-flex flex-column justify-content-between flex-grow-1">
            <div>
              <div class="d-flex justify-content-between align-items-center mb-1">
                <span class="small text-secondary" style="font-size: 0.72rem;">${m.category}</span>
                ${imdbBadgeHtml}
              </div>
              <h6 class="fw-semibold text-truncate mb-1" title="${m.title}" style="font-size: 0.88rem;">${m.title}</h6>
              <div class="small text-secondary text-truncate mb-2" style="font-size: 0.73rem;">
                Dir: ${m.director || 'N/A'}
              </div>
            </div>
            <div class="d-flex gap-1 pt-2 border-top">
              <button class="btn-sm flex-fill ${inWl ? 'btn-pastel-buy' : 'btn-pastel-primary'}" onclick="toggleWatchlist(${m.id}, '${escapeQuotes(m.title)}')">
                <i class="fa-solid ${inWl ? 'fa-check' : 'fa-plus'}"></i> ${inWl ? 'Added' : 'Watchlist'}
              </button>
              <button class="btn-pastel-rate btn-sm flex-fill" onclick="openRatingModal(${m.id}, '${escapeQuotes(m.title)}')">
                Rate
              </button>
              <button class="btn-pastel-view btn-sm flex-fill" onclick="recordInteraction(${m.id}, 'CLICK')">
                View
              </button>
            </div>
          </div>
        </div>
      </div>
    `;
  }).join('');
}

// -------------------------------------------------------------
// LIVE IMDB OFFICIAL API SEARCH & 1-CLICK IMPORT
// -------------------------------------------------------------

async function searchGlobalTmdb() {
  const query = document.getElementById('catalogSearchInput').value.trim();
  if (!query) {
    showToast('Please type a movie or web series name to search live on IMDb.');
    return;
  }

  const container = document.getElementById('globalSearchResultsContainer');
  const summaryEl = document.getElementById('globalSearchQuerySummary');
  const grid = document.getElementById('globalSearchGrid');

  container.style.display = 'block';
  summaryEl.textContent = `Streaming live search from official IMDb API for "${query}"...`;
  grid.innerHTML = `
    <div class="col-12 text-center py-4">
      <div class="spinner-border spinner-border-sm text-warning" role="status"></div>
      <p class="text-secondary small mt-2">Connecting to Live IMDb API &amp; Amazon Media CDN...</p>
    </div>`;

  try {
    const res = await fetch(`/api/tmdb/search?query=${encodeURIComponent(query)}`);
    const results = await res.json();

    if (!results || results.length === 0) {
      grid.innerHTML = `<div class="col-12 text-center py-4 text-secondary small">No titles found on IMDb for "${escapeQuotes(query)}".</div>`;
      summaryEl.textContent = `0 results found on IMDb for "${query}"`;
      return;
    }

    window.currentGlobalSearchResults = results;
    summaryEl.textContent = `Found ${results.length} live IMDb titles for "${query}":`;
    grid.innerHTML = results.map((r, idx) => {
      const isSeries = r.mediaType === 'WEB_SERIES';
      const inLocal = Boolean(r.alreadyInCatalog);
      const imdbBadge = r.imdbId
        ? `<a href="https://www.imdb.com/title/${r.imdbId}/" target="_blank" rel="noopener noreferrer" class="imdb-badge" style="font-size: 0.68rem;" title="View on IMDb"><i class="fa-brands fa-imdb"></i> ${r.imdbId}</a>`
        : `<span class="badge bg-warning text-dark" style="font-size: 0.68rem;">IMDb Verified</span>`;

      return `
        <div class="col">
          <div class="rec-card" style="border: 1px solid rgba(245, 197, 24, 0.4); box-shadow: 0 4px 20px rgba(0,0,0,0.8);">
            <div style="height: 180px; overflow: hidden; background: #000; position: relative;">
              <img src="${r.imageUrl}" alt="${r.title}" onerror="this.onerror=null;this.src='https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=500';" style="width: 100%; height: 100%; object-fit: cover;">
              <span class="pastel-algo-badge" style="top: 8px; left: 8px;">
                ${isSeries ? 'Series' : 'Movie'} · ${r.releaseYear || ''}
              </span>
              <div style="position: absolute; top: 8px; right: 8px;">
                ${imdbBadge}
              </div>
            </div>
            <div class="p-3 d-flex flex-column justify-content-between flex-grow-1">
              <div>
                <h6 class="fw-semibold text-truncate mb-1" title="${r.title}" style="font-size: 0.88rem;">${r.title}</h6>
                <div class="small text-secondary text-truncate mb-1" style="font-size: 0.73rem;">
                  <strong>Stars:</strong> ${r.cast || 'N/A'}
                </div>
                <p class="text-secondary small mb-2 text-truncate-2" style="font-size: 0.72rem; line-height: 1.35;">${r.overview || 'Live title imported from official IMDb records.'}</p>
              </div>
              <div class="pt-2 border-top">
                ${inLocal ? `
                  <button class="btn btn-sm btn-outline-secondary w-100 rounded-pill" disabled style="font-size: 0.75rem;">
                    <i class="fa-solid fa-check me-1"></i> In Local Library
                  </button>
                ` : `
                  <button class="btn btn-sm btn-warning text-dark fw-bold w-100 rounded-pill" onclick="importTmdbTitleByIndex(${idx})">
                    <i class="fa-solid fa-cloud-arrow-down me-1"></i> + Import &amp; Watchlist
                  </button>
                `}
              </div>
            </div>
          </div>
        </div>
      `;
    }).join('');

  } catch (err) {
    grid.innerHTML = `<div class="col-12 text-danger small py-3">Failed to search IMDb API: ${err.message}</div>`;
  }
}

function closeGlobalSearchResults() {
  const container = document.getElementById('globalSearchResultsContainer');
  if (container) {
    container.style.display = 'none';
  }
}

async function importTmdbTitleByIndex(idx) {
  const item = (window.currentGlobalSearchResults || [])[idx];
  if (!item) return;

  try {
    showToast(`Importing '${item.title}' directly from IMDb...`);
    const payload = {
      tmdbId: item.tmdbId,
      mediaType: item.mediaType,
      title: item.title,
      imdbId: item.imdbId,
      imageUrl: item.imageUrl,
      cast: item.cast,
      releaseYear: item.releaseYear
    };

    const res = await fetch(`/api/tmdb/import-and-watchlist?userId=${currentUserId}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    const data = await res.json();
    if (data.success) {
      showToast(data.message);
      await refreshWatchlistData();
      await loadCatalog();
      await loadAIBotInsights();
      await loadRecommendations();
      // Re-run global search to refresh card buttons
      searchGlobalTmdb();
    }
  } catch (err) {
    showToast(`Failed to import title: ${err.message}`);
  }
}

// -------------------------------------------------------------
// ADMIN DASHBOARD & ANALYTICS
// -------------------------------------------------------------

async function loadAdminData() {
  await Promise.all([
    loadAdminSettings(),
    loadAdminAnalysis(),
    loadAdminUsers()
  ]);
}

async function loadAdminSettings() {
  try {
    const res = await fetch('/api/admin/settings');
    const s = await res.json();

    if (s.algorithmMode === 'HYBRID') document.getElementById('modeHybrid').checked = true;
    else if (s.algorithmMode === 'CONTENT_BASED') document.getElementById('modeContent').checked = true;
    else document.getElementById('modeCollab').checked = true;

    document.getElementById('contentWeightSlider').value = s.contentWeight;
    document.getElementById('contentWeightValue').textContent = s.contentWeight.toFixed(2);
    document.getElementById('collabWeightSlider').value = s.collaborativeWeight;
    document.getElementById('collabWeightValue').textContent = s.collaborativeWeight.toFixed(2);

    document.getElementById('simThresholdInput').value = s.similarityThreshold;
    document.getElementById('topKInput').value = s.topKRecommendations;
    document.getElementById('minInteractionsInput').value = s.minInteractionsRequired;

    onModeChange();
  } catch (err) {
    console.error('Error loading admin settings:', err);
  }
}

function onModeChange() {
  const isHybrid = document.getElementById('modeHybrid').checked;
  const container = document.getElementById('weightsContainer');
  container.style.opacity = isHybrid ? '1' : '0.4';
  document.getElementById('contentWeightSlider').disabled = !isHybrid;
  document.getElementById('collabWeightSlider').disabled = !isHybrid;
}

function syncWeights(changed) {
  if (changed === 'content') {
    const cVal = parseFloat(document.getElementById('contentWeightSlider').value);
    document.getElementById('contentWeightValue').textContent = cVal.toFixed(2);
    const colVal = (1.0 - cVal).toFixed(2);
    document.getElementById('collabWeightSlider').value = colVal;
    document.getElementById('collabWeightValue').textContent = colVal;
  } else {
    const colVal = parseFloat(document.getElementById('collabWeightSlider').value);
    document.getElementById('collabWeightValue').textContent = colVal.toFixed(2);
    const cVal = (1.0 - colVal).toFixed(2);
    document.getElementById('contentWeightSlider').value = cVal;
    document.getElementById('contentWeightValue').textContent = cVal;
  }
}

async function saveAdminSettings(e) {
  e.preventDefault();

  const mode = document.querySelector('input[name="algorithmMode"]:checked').value;
  const contentWeight = parseFloat(document.getElementById('contentWeightSlider').value);
  const collabWeight = parseFloat(document.getElementById('collabWeightSlider').value);
  const simThreshold = parseFloat(document.getElementById('simThresholdInput').value);
  const topK = parseInt(document.getElementById('topKInput').value);
  const minInteractions = parseInt(document.getElementById('minInteractionsInput').value);

  const payload = {
    algorithmMode: mode,
    contentWeight: contentWeight,
    collaborativeWeight: collabWeight,
    similarityThreshold: simThreshold,
    topKRecommendations: topK,
    minInteractionsRequired: minInteractions
  };

  try {
    const res = await fetch('/api/admin/settings', {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    const data = await res.json();
    if (data.success) {
      showToast(data.message);
      loadAdminAnalysis();
    }
  } catch (err) {
    showToast('Failed to update settings');
  }
}

async function loadAdminAnalysis() {
  try {
    const res = await fetch('/api/admin/analysis');
    const r = await res.json();

    document.getElementById('kpiServed').textContent = r.totalRecommendationsServed;
    document.getElementById('kpiClicks').textContent = r.totalClicks;
    document.getElementById('kpiCtr').textContent = r.ctrPercentage.toFixed(1) + '%';
    document.getElementById('kpiConversion').textContent = r.conversionRatePercentage.toFixed(1) + '%';
    document.getElementById('kpiMae').textContent = r.meanAbsoluteError.toFixed(2);
    document.getElementById('kpiUsers').textContent = r.activeUsersCount;

    const sugBox = document.getElementById('aiSuggestionsContainer');
    if (r.diagnosticSuggestions && r.diagnosticSuggestions.length > 0) {
      sugBox.innerHTML = r.diagnosticSuggestions.map(s => `
        <div class="pastel-suggestion-card">
          ${s}
        </div>
      `).join('');
    } else {
      sugBox.innerHTML = '<p class="text-secondary small">No suggestions generated yet.</p>';
    }

    renderPastelCharts(r);

  } catch (err) {
    console.error('Error loading analysis:', err);
  }
}

function renderPastelCharts(report) {
  // Category CTR Chart
  const ctxCat = document.getElementById('categoryCtrChart').getContext('2d');
  const catLabels = Object.keys(report.categoryCtrMap || {});
  const catValues = Object.values(report.categoryCtrMap || {});

  if (categoryCtrChartInstance) {
    categoryCtrChartInstance.destroy();
  }

  categoryCtrChartInstance = new Chart(ctxCat, {
    type: 'bar',
    data: {
      labels: catLabels.length > 0 ? catLabels : ['Sci-Fi', 'Crime', 'Drama', 'Action', 'Thriller'],
      datasets: [{
        data: catValues.length > 0 ? catValues : [32.0, 28.5, 22.0, 30.5, 25.0],
        backgroundColor: '#e50914',
        borderRadius: 8,
        borderSkipped: false
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: { legend: { display: false } },
      scales: {
        x: { 
          grid: { display: false },
          ticks: { color: '#9ca3af' }
        },
        y: {
          beginAtZero: true,
          grid: { color: 'rgba(255, 255, 255, 0.08)' },
          ticks: { 
            color: '#9ca3af',
            callback: v => v + '%' 
          }
        }
      }
    }
  });

  // Interaction Doughnut Chart
  const ctxInt = document.getElementById('interactionsChart').getContext('2d');
  const intData = report.interactionBreakdown || { Views: 4, Clicks: 7, Ratings: 8, Purchases: 4 };

  if (interactionsChartInstance) {
    interactionsChartInstance.destroy();
  }

  interactionsChartInstance = new Chart(ctxInt, {
    type: 'doughnut',
    data: {
      labels: Object.keys(intData),
      datasets: [{
        data: Object.values(intData),
        backgroundColor: ['#e50914', '#b20710', '#ff4d5a', '#6b0a11'],
        borderWidth: 2,
        borderColor: '#140e12'
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: {
          position: 'bottom',
          labels: { 
            boxWidth: 12, 
            font: { size: 11 },
            color: '#e2e8f0'
          }
        }
      }
    }
  });
}

async function loadAdminUsers() {
  try {
    const res = await fetch('/api/admin/users');
    const users = await res.json();

    const tbody = document.getElementById('userProfilesTableBody');
    tbody.innerHTML = users.map(u => `
      <tr style="border-bottom: 1px solid var(--border-color);">
        <td>
          <div class="d-flex align-items-center gap-2">
            <img src="${u.avatarUrl || 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=100'}" class="rounded-circle" width="32" height="32" alt="">
            <div>
              <div class="fw-semibold small">${u.name}</div>
            </div>
          </div>
        </td>
        <td class="small text-secondary">${u.email}</td>
        <td>
          <span class="badge" style="background-color: ${u.role === 'ADMIN' ? 'rgba(229, 9, 20, 0.25)' : 'rgba(255, 255, 255, 0.08)'}; color: ${u.role === 'ADMIN' ? '#ff6b76' : '#cbd5e1'}; border: 1px solid ${u.role === 'ADMIN' ? 'rgba(229, 9, 20, 0.4)' : 'rgba(255, 255, 255, 0.1)'};">
            ${u.role}
          </span>
        </td>
        <td>
          <div class="d-flex flex-wrap gap-1">
            ${(u.preferredCategories || []).length > 0 
              ? u.preferredCategories.map(c => `<span class="pastel-tag">${c}</span>`).join('')
              : '<span class="text-secondary small">None</span>'}
          </div>
        </td>
        <td>
          <span class="small fw-semibold text-secondary">${u.interactionCount} events</span>
        </td>
        <td class="text-end">
          ${u.role === 'USER' ? `
            <button class="btn-pastel-view btn-sm" onclick="switchToUserPersona(${u.id})">
              Inspect
            </button>
          ` : '<span class="text-secondary small">Root</span>'}
        </td>
      </tr>
    `).join('');

  } catch (err) {
    console.error('Error loading admin users:', err);
  }
}

function switchToUserPersona(userId) {
  currentUserId = userId;
  switchDashboard('user');
  updateCurrentUserInfo();
  refreshWatchlistData();
  loadUserPreferences();
  loadAIBotInsights();
  loadRecommendations();
  showToast(`Switched view to profile: ${currentUser ? currentUser.name : '#' + userId}`);
}
