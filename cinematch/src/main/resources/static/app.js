
// ======================================
// CINEMATCH FRONTEND JAVASCRIPT
// ======================================

const TOKEN_KEY = "token";

let likedMovieIds = new Set();

const PLACEHOLDER_POSTER =
    "data:image/svg+xml;charset=UTF-8," +
    encodeURIComponent(`
        <svg xmlns="http://www.w3.org/2000/svg"
             width="400" height="600">
            <rect width="100%" height="100%" fill="#222222"/>
            <text x="50%" y="48%"
                  fill="#E50914"
                  font-size="30"
                  text-anchor="middle">
                CINEMATCH
            </text>
            <text x="50%" y="56%"
                  fill="white"
                  font-size="18"
                  text-anchor="middle">
                Poster unavailable
            </text>
        </svg>
    `);


// ======================================
// COMMON FUNCTIONS
// ======================================

function getToken() {
    return localStorage.getItem(TOKEN_KEY);
}


function showMessage(element, message, type = "error") {

    if (!element) return;

    element.textContent = message;
    element.className = `message ${type}`;
}


function authHeaders(extra = {}) {

    const headers = { ...extra };
    const token = getToken();

    if (token) {
        headers.Authorization = `Bearer ${token}`;
    }

    return headers;
}


// ======================================
// COMMON API REQUEST
// ======================================

async function apiRequest(path, options = {}) {

    const response = await fetch(path, {
        ...options,
        headers: authHeaders(options.headers || {})
    });

    const raw = await response.text();

    let data = {};

    try {
        data = raw ? JSON.parse(raw) : {};
    } catch {
        data = { message: raw };
    }

    if (!response.ok) {

        const message =
            data.message ||
            data.error ||
            data.detail ||
            `Request failed (${response.status})`;

        throw new Error(message);
    }

    return data;
}


// ======================================
// AUTHENTICATION ERROR
// ======================================

function handleAuthenticationError(error) {

    if (
        error.message.includes("401") ||
        error.message.toLowerCase().includes("unauthorized")
    ) {

        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem("userEmail");

        window.location.replace("/login.html");

        return true;
    }

    return false;
}


// ======================================
// LOGIN
// ======================================

const loginForm = document.getElementById("loginForm");

if (loginForm) {

    loginForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        const messageBox =
            document.getElementById("formMessage");

        const button =
            loginForm.querySelector("button[type='submit']");

        button.disabled = true;
        button.textContent = "Logging in...";

        try {

            const data = await apiRequest("/api/auth/login", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({

                    email:
                        document.getElementById("email").value.trim(),

                    password:
                    document.getElementById("password").value

                })

            });

            if (!data.token) {
                throw new Error("Login response did not contain a JWT token.");
            }

            localStorage.setItem(TOKEN_KEY, data.token);

            localStorage.setItem(
                "userEmail",
                document.getElementById("email").value.trim()
            );

            window.location.href = "/dashboard.html";

        } catch (error) {

            showMessage(messageBox, error.message);

        } finally {

            button.disabled = false;
            button.textContent = "Login";

        }

    });

}


// ======================================
// REGISTRATION
// ======================================

const registerForm =
    document.getElementById("registerForm");

if (registerForm) {

    registerForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        const messageBox =
            document.getElementById("formMessage");

        const button =
            registerForm.querySelector("button[type='submit']");

        button.disabled = true;
        button.textContent = "Creating account...";

        try {

            const data = await apiRequest("/api/auth/register", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({

                    name:
                        document.getElementById("name").value.trim(),

                    email:
                        document.getElementById("email").value.trim(),

                    password:
                    document.getElementById("password").value

                })

            });

            showMessage(
                messageBox,
                data.message || "Account created successfully!",
                "success"
            );

            registerForm.reset();

            setTimeout(function() {
                window.location.href = "/login.html";
            }, 1200);

        } catch (error) {

            showMessage(messageBox, error.message);

        } finally {

            button.disabled = false;
            button.textContent = "Create Account";

        }

    });

}


// ======================================
// LOAD LIKED MOVIES
// ======================================

async function loadLikedMovies() {

    try {

        const movies = await apiRequest("/api/likes");

        likedMovieIds = new Set(
            Array.isArray(movies)
                ? movies
                    .map(movie => Number(movie.movieId))
                    .filter(id => Number.isFinite(id))
                : []
        );

        renderMovies(
            "likedMovies",
            movies,
            "You have not liked any movies yet."
        );

    } catch (error) {

        console.error("Could not load liked movies:", error);

        const container =
            document.getElementById("likedMovies");

        if (container) {
            container.textContent = "Unable to load liked movies.";
        }

        handleAuthenticationError(error);
    }
}


// ======================================
// LIKE / UNLIKE MOVIE
// ======================================

async function toggleLike(movieId, button) {

    if (!getToken()) {
        window.location.href = "/login.html";
        return;
    }

    const id = Number(movieId);

    if (!Number.isFinite(id)) {
        return;
    }

    const alreadyLiked = likedMovieIds.has(id);

    button.disabled = true;

    try {

        if (alreadyLiked) {

            await apiRequest(`/api/likes/${id}`, {
                method: "DELETE"
            });

            likedMovieIds.delete(id);

            button.textContent = "♡ Like";

        } else {

            await apiRequest(`/api/likes/${id}`, {
                method: "POST"
            });

            likedMovieIds.add(id);

            button.textContent = "♥ Liked";

        }

        await loadLikedMovies();
        await loadPersonalizedRecommendations();

    } catch (error) {

        alert("Like operation failed: " + error.message);

        handleAuthenticationError(error);

    } finally {

        button.disabled = false;

    }
}


// ======================================
// ADD MOVIE FROM OMDb
// ======================================

async function addMovieToCineMatch(movie, button) {

    if (!getToken()) {
        window.location.href = "/login.html";
        return;
    }

    if (!movie.imdbId) {
        alert("IMDb ID is missing for this movie.");
        return;
    }

    button.disabled = true;
    button.textContent = "Adding movie...";

    try {

        const savedMovie = await apiRequest(
            `/api/movies/omdb/save?imdbId=${encodeURIComponent(movie.imdbId)}`
        );

        alert("Movie added to CineMatch successfully!");

        await loadDashboard();
        await loadLikedMovies();
        await loadPersonalizedRecommendations();

        const searchResults =
            document.getElementById("searchResults");

        if (searchResults) {

            const cards =
                searchResults.querySelectorAll(".movie-card");

            cards.forEach(card => {

                const title = card.querySelector("h3");

                if (
                    title &&
                    title.textContent === savedMovie.title
                ) {

                    const updatedCard =
                        createMovieCard(savedMovie);

                    card.replaceWith(updatedCard);
                }

            });

        }

    } catch (error) {

        alert("Could not add movie: " + error.message);

        button.disabled = false;
        button.textContent = "＋ Add to CineMatch";

        handleAuthenticationError(error);

    }

}


// ======================================
// CREATE MOVIE CARD
// ======================================

function createMovieCard(movie) {

    const card = document.createElement("article");
    card.className = "movie-card";

    const poster = document.createElement("img");

    poster.alt = movie.title || "Movie poster";
    poster.loading = "lazy";

    poster.onerror = function() {

        this.onerror = null;
        this.src = PLACEHOLDER_POSTER;

    };

    const posterUrl =
        typeof movie.poster === "string"
            ? movie.poster.trim()
            : "";

    if (
        posterUrl &&
        posterUrl !== "N/A" &&
        /^https?:\/\//i.test(posterUrl)
    ) {

        poster.src = posterUrl;

    } else {

        poster.src = PLACEHOLDER_POSTER;

    }

    const info = document.createElement("div");
    info.className = "movie-info";

    const title = document.createElement("h3");
    title.textContent = movie.title || "Unknown Movie";

    const genre = document.createElement("p");
    genre.textContent = movie.genre || "Genre unavailable";

    const rating = document.createElement("p");

    rating.textContent =
        movie.imdbRating && movie.imdbRating !== "N/A"
            ? "⭐ " + movie.imdbRating
            : "Rating unavailable";

    info.appendChild(title);
    info.appendChild(genre);
    info.appendChild(rating);

    // Add Like button for movies already saved in database

    if (movie.movieId != null) {

        const likeButton = document.createElement("button");

        const id = Number(movie.movieId);

        likeButton.textContent =
            likedMovieIds.has(id)
                ? "♥ Liked"
                : "♡ Like";

        likeButton.addEventListener("click", function() {
            toggleLike(id, likeButton);
        });

        info.appendChild(likeButton);

    }

    // Add movie button for OMDb search results

    else if (movie.imdbId) {

        const addButton = document.createElement("button");

        addButton.textContent = "＋ Add to CineMatch";

        addButton.addEventListener("click", function() {
            addMovieToCineMatch(movie, addButton);
        });

        info.appendChild(addButton);

    }

    card.appendChild(poster);
    card.appendChild(info);

    return card;
}


// ======================================
// DISPLAY MOVIES
// ======================================

function renderMovies(containerId, movies, emptyText) {

    const container =
        document.getElementById(containerId);

    if (!container) {
        return;
    }

    container.replaceChildren();

    if (!Array.isArray(movies) || movies.length === 0) {

        const empty = document.createElement("p");

        empty.className = "muted";
        empty.textContent = emptyText;

        container.append(empty);

        return;
    }

    movies.forEach(function(movie) {

        container.append(createMovieCard(movie));

    });

}


// ======================================
// DASHBOARD API
// ======================================

async function loadDashboard() {

    if (!document.getElementById("personalizedMovies")) {
        return;
    }

    if (!getToken()) {
        window.location.replace("/login.html");
        return;
    }

    try {

        const data = await apiRequest("/api/dashboard");

        renderMovies(
            "recentMovies",
            data.recentlyAddedMovies,
            "No recently added movies yet."
        );

        renderMovies(
            "popularMovies",
            data.popularMovies,
            "No popular movies available yet."
        );

    } catch (error) {

        const box =
            document.getElementById("dashboardMessage");

        showMessage(box, error.message);

        handleAuthenticationError(error);

    }

}


// ======================================
// PERSONALIZED RECOMMENDATIONS
// ======================================

async function loadPersonalizedRecommendations() {

    const container =
        document.getElementById("personalizedMovies");

    if (!container) {
        return;
    }

    try {

        const movies = await apiRequest(
            "/api/recommendations/for-you"
        );

        renderMovies(
            "personalizedMovies",
            movies,
            "Like some movies to get personalized recommendations."
        );

    } catch (error) {

        console.error("Recommendation error:", error);

        container.textContent =
            "Unable to load personalized recommendations.";

        handleAuthenticationError(error);

    }

}


// ======================================
// INITIAL DASHBOARD LOAD
// ======================================

async function initializeDashboard() {

    if (!document.getElementById("personalizedMovies")) {
        return;
    }

    if (!getToken()) {
        window.location.replace("/login.html");
        return;
    }

    try {

        const likedMovies = await apiRequest("/api/likes");

        likedMovieIds = new Set(
            Array.isArray(likedMovies)
                ? likedMovies
                    .map(movie => Number(movie.movieId))
                    .filter(id => Number.isFinite(id))
                : []
        );

        renderMovies(
            "likedMovies",
            likedMovies,
            "You have not liked any movies yet."
        );

    } catch (error) {

        console.error("Liked movies error:", error);

        handleAuthenticationError(error);

    }

    await loadDashboard();

    await loadPersonalizedRecommendations();

}


// ======================================
// MOVIE SEARCH
// ======================================

const searchForm =
    document.getElementById("movieSearchForm");

if (searchForm) {

    searchForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        const title = document
            .getElementById("movieSearchInput")
            .value.trim();

        const results =
            document.getElementById("searchResults");

        if (!title || !results) {
            return;
        }

        results.textContent = "Searching movies...";

        try {

            let movies = [];

            // STEP 1: Search MySQL

            try {

                movies = await apiRequest(
                    `/api/movies/search?title=${encodeURIComponent(title)}`
                );

            } catch (databaseError) {

                console.log(
                    "Database search:",
                    databaseError.message
                );

            }

            // STEP 2: Search OMDb if MySQL has no results

            if (!Array.isArray(movies) || movies.length === 0) {

                const omdbResponse = await apiRequest(
                    `/api/movies/omdb?title=${encodeURIComponent(title)}`
                );

                const omdbMovies =
                    Array.isArray(omdbResponse.Search)
                        ? omdbResponse.Search
                        : [];

                movies = omdbMovies

                    .filter(movie =>
                        (movie.Type || "").toLowerCase() === "movie"
                    )

                    .map(movie => ({

                        title: movie.Title,
                        year: movie.Year,
                        poster: movie.Poster,
                        imdbId: movie.imdbID,
                        genre: "Movie",
                        plot: "",
                        imdbRating: ""

                    }));

            }

            // STEP 3: Display search results

            renderMovies(
                "searchResults",
                movies,
                "No matching movies found."
            );

        } catch (error) {

            console.error("Movie search error:", error);

            results.textContent =
                "Movie search failed: " + error.message;

            handleAuthenticationError(error);

        }

    });

}


// ======================================
// GEMINI AI CHATBOT
// ======================================

const chatForm =
    document.getElementById("chatForm");

if (chatForm) {

    if (!getToken()) {
        window.location.replace("/login.html");
    }

    chatForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        const input =
            document.getElementById("chatInput");

        const message =
            input.value.trim();

        const status =
            document.getElementById("chatStatus");

        if (!message) {
            return;
        }

        addChatMessage("user", message);

        input.value = "";

        const button =
            chatForm.querySelector("button");

        button.disabled = true;

        status.textContent =
            "CineMatch AI is thinking...";

        try {

            const data = await apiRequest("/api/chat", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    message: message
                })

            });

            const reply =
                data.reply ??
                data.response ??
                data.message ??
                "The AI returned an empty response.";

            addChatMessage("ai", String(reply));

            status.textContent = "Response received.";

        } catch (error) {

            addChatMessage(
                "ai",
                "Sorry, I couldn't get a response. " + error.message
            );

            status.textContent = "Request failed.";

            handleAuthenticationError(error);

        } finally {

            button.disabled = false;
            input.focus();

        }

    });

}


// ======================================
// DISPLAY CHAT MESSAGES
// ======================================

function addChatMessage(type, text) {

    const log =
        document.getElementById("chatLog");

    if (!log) {
        return;
    }

    const bubble =
        document.createElement("div");

    bubble.className =
        `chat-message ${type}`;

    bubble.textContent = text;

    log.append(bubble);

    log.scrollTop = log.scrollHeight;

}


// ======================================
// LOGOUT
// ======================================

const logoutButton =
    document.getElementById("logoutButton");

if (logoutButton) {

    logoutButton.addEventListener("click", function() {

        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem("userEmail");

        likedMovieIds.clear();

        window.location.href = "/login.html";

    });

}


// ======================================
// START DASHBOARD
// ======================================

initializeDashboard();
