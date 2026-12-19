// Draws every <canvas data-chart="bar|doughnut"> using its data-labels and data-values ("|" separated).
(function () {
  if (typeof Chart === 'undefined') return;
  var colors = ['#0d9488', '#2563eb', '#f59e0b', '#ef4444', '#8b5cf6', '#10b981', '#ec4899'];

  document.querySelectorAll('canvas[data-chart]').forEach(function (canvas) {
    var labels = (canvas.dataset.labels || '').split('|').filter(Boolean);
    var values = (canvas.dataset.values || '').split('|').filter(Boolean).map(Number);
    var total = values.reduce(function (a, b) { return a + b; }, 0);

    if (labels.length === 0 || total === 0) {
      var note = document.createElement('div');
      note.className = 'text-muted text-center py-5';
      note.textContent = 'No data yet';
      canvas.replaceWith(note);
      return;
    }

    var type = canvas.dataset.chart;
    var isBar = type === 'bar';
    new Chart(canvas, {
      type: type,
      data: {
        labels: labels,
        datasets: [{
          label: canvas.dataset.label || '',
          data: values,
          backgroundColor: colors,
          borderRadius: isBar ? 8 : 0,
          borderWidth: 0
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: !isBar, position: 'bottom' } },
        scales: isBar ? { y: { beginAtZero: true, ticks: { precision: 0 } } } : {}
      }
    });
  });
})();
