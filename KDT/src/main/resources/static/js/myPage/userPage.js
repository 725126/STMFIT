let textLength = 15;
const elements = document.querySelectorAll('.shortContent');
elements.forEach(el => {
    const text = el.textContent;
    if (text && text.length > textLength) {
        el.textContent = text.slice(0, textLength) + '...';
    }
});