function top100in2weeks(returnUrl) {
    const encodedReturnUrl = encodeURIComponent(returnUrl || '');
    window.location.href = `/steam/top100in2weeks?returnUrl=${encodedReturnUrl}`;
}

function top100forever(returnUrl) {
    const encodedReturnUrl = encodeURIComponent(returnUrl || '');
    window.location.href = `/steam/top100forever?returnUrl=${encodedReturnUrl}`;
}

function top100owned(returnUrl) {
    const encodedReturnUrl = encodeURIComponent(returnUrl || '');
    window.location.href = `/steam/top100owned?returnUrl=${encodedReturnUrl}`;
}

function appdetails(appid, returnUrl) {
    const encodedReturnUrl = encodeURIComponent(returnUrl || '');
    window.location.href = `/steam/appdetails?appid=${appid}&returnUrl=${encodedReturnUrl}`;
}

function gamesByGenre(genre, returnUrl) {
    const encodedReturnUrl = encodeURIComponent(returnUrl || '');
    const encodedGenre = encodeURIComponent(genre);
    window.location.href = `/steam/genre?genre=${encodedGenre}&returnUrl=${encodedReturnUrl}`;
}

function gamesByTag(tag, returnUrl) {
    const encodedReturnUrl = encodeURIComponent(returnUrl || '');
    const encodedTag = encodeURIComponent(tag);
    window.location.href = `/steam/tag?tag=${encodedTag}&returnUrl=${encodedReturnUrl}`;
}

function allGames(page = 0, returnUrl) {
    const encodedReturnUrl = encodeURIComponent(returnUrl || '');
    window.location.href = `/steam/all?page=${page}&returnUrl=${encodedReturnUrl}`;
}

function detailGameStore(gameid, returnUrl) {
    const encodedReturnUrl = encodeURIComponent(returnUrl || '');
    window.location.href = `/steam/detail/game/store?gameid=${gameid}&returnUrl=${encodedReturnUrl}`;
}

function pathFileDownLoad(returnUrl) {
    const encodedReturnUrl = encodeURIComponent(returnUrl || '');
    window.location.href = `/pathFile/downLoad?returnUrl=${encodedReturnUrl}`;
}

function autoUpdate(returnUrl) {
    const encodedReturnUrl = encodeURIComponent(returnUrl || '');
    window.location.href = `/steam/autoUpdate?returnUrl=${encodedReturnUrl}`;
}

function gameUpdate(gameid, returnUrl) {
    const encodedReturnUrl = encodeURIComponent(returnUrl || '');
    window.location.href = `/steam/update/game?gameid=${gameid}&returnUrl=${encodedReturnUrl}`;
}
