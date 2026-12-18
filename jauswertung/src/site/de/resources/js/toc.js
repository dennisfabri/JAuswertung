document.addEventListener('DOMContentLoaded', function () {
  var body = document.getElementById('bodyColumn');
  var row = body && body.parentElement;
  if (!row) {
    return;
  }
  var headings = body.querySelectorAll('h2, h3');
  if (headings.length < 2) {
    return;
  }
  var aside = document.createElement('aside');
  aside.id = 'toc';
  row.appendChild(aside);
  row.classList.add('has-toc');
  var nav = document.createElement('nav');
  nav.setAttribute('aria-label', 'Inhalt dieser Seite');
  var root = document.createElement('ul');
  var current = root;
  var links = [];
  headings.forEach(function (h) {
    var anchor = h.previousElementSibling;
    var id = h.id || (anchor && anchor.tagName === 'A' ? anchor.id : '');
    if (!id) {
      return;
    }
    var li = document.createElement('li');
    var a = document.createElement('a');
    a.href = '#' + id;
    a.textContent = h.textContent;
    li.appendChild(a);
    if (h.tagName === 'H3' && root.lastElementChild) {
      var parent = root.lastElementChild;
      current = parent.querySelector('ul');
      if (!current) {
        current = document.createElement('ul');
        parent.appendChild(current);
      }
      current.appendChild(li);
    } else {
      root.appendChild(li);
    }
    links.push({ link: a, heading: h });
  });
  nav.appendChild(root);
  aside.appendChild(nav);

  var update = function () {
    var active = links[0];
    links.forEach(function (entry) {
      if (entry.heading.getBoundingClientRect().top < 120) {
        active = entry;
      }
    });
    links.forEach(function (entry) {
      entry.link.classList.toggle('active', entry === active);
    });
  };
  window.addEventListener('scroll', update, { passive: true });
  update();
});
