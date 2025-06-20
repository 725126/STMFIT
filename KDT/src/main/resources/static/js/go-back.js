function goBack() {
    const prevUrl = sessionStorage.getItem('prevUrl');
    if (prevUrl) {
        sessionStorage.removeItem('prevUrl');
        window.location.href = prevUrl;
    } else {
        window.location.href = '/homePage/main'; // fallback
    }
}