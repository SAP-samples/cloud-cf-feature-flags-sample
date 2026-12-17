document.addEventListener('DOMContentLoaded', function () {
    const evaluationAnchor = document.getElementById('evaluation-anchor');

    evaluationAnchor.addEventListener('click', function () {
        const name = document.getElementById('feature-flag-name-input').value;
        const identifier = document.getElementById('feature-flag-identifier-input').value;
        const encodedName = encodeURIComponent(name);
        const encodedIdentifier = encodeURIComponent(identifier);
        evaluationAnchor.href = `/evaluate/${encodedName}?identifier=${encodedIdentifier}`;
    });

    document.addEventListener('keypress', function (event) {
        if (event.key === 'Enter') {
            event.preventDefault();
            evaluationAnchor.click();
        }
    });
});
