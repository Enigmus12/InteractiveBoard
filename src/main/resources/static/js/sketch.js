// Boceto colaborativo usando p5.js y polling simple al servidor.
let myColor = '#000000';
let strokes = []; 
let pollingInterval = 500; // ms
let lastFetch = 0;
let sending = false;

function setup() {
  let wrapper = document.getElementById('p5wrapper');
  if (!wrapper) {
    wrapper = document.createElement('div');
    wrapper.id = 'p5wrapper';
    wrapper.className = 'p5CanvasWrapper';
    const ref = document.getElementById('root') || document.body;
    ref.parentNode.insertBefore(wrapper, ref.nextSibling);
  }
  const cnv = createCanvas(640, 480);
  cnv.parent(wrapper);
  background(255);

  // Pedir al servidor el color asignado
  fetch('/assignColor')
    .then(r => r.json())
    .then(j => {
      myColor = j.color || '#000000';
      const el = document.getElementById('mycolor');
      if (el) el.textContent = myColor;
    })
    .catch(err => console.error('assignColor failed', err));

  // Botón borrar
  const clearBtn = document.getElementById('clearBtn');
  if (clearBtn) {
    clearBtn.addEventListener('click', () => {
      fetch('/clear', { method: 'POST' })
        .then(() => {
          background(255);
        })
        .catch(err => console.error('clear failed', err));
    });
  }
}

function draw() {
  // Consultar el servidor periódicamente por nuevos trazos
  if (millis() - lastFetch > pollingInterval) {
    lastFetch = millis();
    fetch('/board')
      .then(r => r.json())
      .then(list => {
        strokes = list || [];
      })
      .catch(err => console.error('board fetch failed', err));
  }

  // Redibujar todos los trazos
  background(255);
  noStroke();
  for (let i = 0; i < strokes.length; i++) {
    const s = strokes[i];
    fill(s.color || '#000000');
    ellipse(s.x, s.y, s.size || 6, s.size || 6);
  }
}

function mouseDragged() {
  // Al arrastrar, enviar un trazo al servidor
  const s = { x: mouseX, y: mouseY, color: myColor, size: 8, pressed: true };
  fetch('/stroke', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(s)
  }).catch(err => console.error('post stroke failed', err));
}

