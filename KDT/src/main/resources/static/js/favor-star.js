function toggleFavorite(buttonElement) {
  const icon = buttonElement.querySelector(".favorite-icon");
  const gameId = buttonElement.dataset.gameId;

  const isFavorited = icon.classList.contains("bi-star-fill");
  if (isFavorited) {
    icon.classList.remove("bi-star-fill");
    icon.classList.add("bi-star");
    buttonElement.classList.remove("text-yellow-400");
  } else {
    icon.classList.remove("bi-star");
    icon.classList.add("bi-star-fill");
    buttonElement.classList.add("text-yellow-400");
  }

  // 👉 필요시 fetch 연동 자리
  // fetch(`/api/favorite?gameId=${gameId}`, {
  //   method: isFavorited ? 'DELETE' : 'POST'
  // });
}
