// function toggleFavorite(buttonElement) {
//   const icon = buttonElement.querySelector(".favorite-icon");
//   const gameId = buttonElement.dataset.gameId;
//
//   const isFavorited = icon.classList.contains("bi-star-fill");
//   if (isFavorited) {
//     icon.classList.remove("bi-star-fill");
//     icon.classList.add("bi-star");
//     buttonElement.classList.remove("text-yellow-400");
//   } else {
//     icon.classList.remove("bi-star");
//     icon.classList.add("bi-star-fill");
//     buttonElement.classList.add("text-yellow-400");
//   }
//
//   // 👉 필요시 fetch 연동 자리
//   // fetch(`/api/favorite?gameId=${gameId}`, {
//   //   method: isFavorited ? 'DELETE' : 'POST'
//   // });
// }
function toggleFavorite(communityId) {
  const icon = document.getElementById(`favoriteIcon-${communityId}`);
  const isFavorited = icon.classList.contains("bi-star-fill");

  const method = isFavorited ? "DELETE" : "POST";

  fetch(`/api/favorite/${communityId}`, {
    method,
    headers: {
      'Content-Type': 'application/json'
    }
  }).then(res => {
    if (res.ok) {
      icon.classList.toggle("bi-star");
      icon.classList.toggle("bi-star-fill");
      icon.classList.toggle("text-yellow-300");
    } else {
      res.text().then(alert);
    }
  });
}

