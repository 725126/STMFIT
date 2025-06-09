const stateMap = {
    SINGLE: ["싱글", "bg-secondary"],
    MULTI: ["멀티", "bg-secondary"],
    COOP: ["", "bg-warning text-dark"],
    MMO: ["", "bg-primary"],
    ISFREE: ["", "bg-info text-dark"],
    FREETOPLAY: ["", "bg-warning"],
    PURCHASEAVAIL: ["", "bg-danger"],
    DARK: ["", "bg-danger"],
    CUTE: ["", "bg-dark"],
    MUSIC: ["", "bg-danger"],
    HUMOR: ["", "bg-success"],
    COMEDY: ["", "bg-indigo"],
    HORROR: ["", "bg-danger"],
    STORYRICH: ["", "bg-teal"],
    RELAXING: ["", "bg-orange"],
    GORE: ["", "bg-yellow text-dark"],
    SURVIVE: ["", "bg-green"],
    STRATGY: ["", "bg-success"],
    PUZZLE: ["", "bg-success"],
    SCIFI: ["", "bg-purple"],
    FANTASY: ["", "bg-pink"],
    ACTION: ["", "bg-blue"],
    VIOLENT: ["", "bg-cyan"],
    SHOOTER: ["", "bg-success"],
    SPORT: ["", "bg-orange"],
    RACING: ["", "bg-orange"],
    FARM: ["", "bg-orange"],
    SIMULATION: ["", "bg-orange"],
    BUILDING: ["", "bg-orange"]
}

document.querySelectorAll(".CheckTag").forEach(td => {
    const state = td.dataset.state;
    const [label, badgeClass] = stateMap[state] || ["알 수 없음", "bg-light text-dark"];
    td.innerHTML = `<span class="badge ${badgeClass}">${label}</span>`;
});