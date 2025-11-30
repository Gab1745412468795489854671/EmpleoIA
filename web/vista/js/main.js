// =====================
//  FUNCIONALIDAD PRINCIPAL
// =====================
document.addEventListener('DOMContentLoaded', () => {
  const tabs = document.querySelectorAll('.tab');
  const sideLinks = document.querySelectorAll('.side-link');
  const views = document.querySelectorAll('.view');

  // Mostrar una vista específica
  const showView = (id) => {
    views.forEach(v => v.classList.add('hidden'));
    const targetView = document.getElementById(id);
    if (targetView) {
      targetView.classList.remove('hidden');
    }
  };

  // Cambiar entre pestañas (Usuario / Empresa)
  tabs.forEach(tab => {
    tab.addEventListener('click', () => {
      tabs.forEach(t => t.classList.remove('active'));
      tab.classList.add('active');
      const tipo = tab.dataset.tab;
      if (tipo === 'usuario') {
        document.querySelectorAll('[data-section^="usuario"]').forEach(l => l.classList.remove('hidden'));
        document.querySelectorAll('[data-section^="empresa"]').forEach(l => l.classList.add('hidden'));
        showView('usuario-detalles');
      } else {
        document.querySelectorAll('[data-section^="empresa"]').forEach(l => l.classList.remove('hidden'));
        document.querySelectorAll('[data-section^="usuario"]').forEach(l => l.classList.add('hidden'));
        showView('empresa-detalles');
      }
    });
  });

  // Navegación lateral
  sideLinks.forEach(link => {
    link.addEventListener('click', (e) => {
      e.preventDefault();
      const target = link.dataset.section;
      showView(target);
    });
  });

  // Botones "Siguiente" y "Regresar"
  document.querySelectorAll('[data-target]').forEach(btn => {
    btn.addEventListener('click', () => {
      const target = btn.dataset.target;
      showView(target);
    });
  });

  // ========================================
  // 🔥 DETECTAR HASH PARA USUARIOS
  // ========================================
  const hash = window.location.hash.substring(1);
  
  if (hash === 'usuario-habilidades') {
    views.forEach(v => v.classList.add('hidden'));
    
    const habilidadesView = document.getElementById('usuario-habilidades');
    if (habilidadesView) {
      habilidadesView.classList.remove('hidden');
    }
    
    sideLinks.forEach(link => {
      link.classList.remove('active');
      if (link.getAttribute('data-section') === 'usuario-habilidades') {
        link.classList.add('active');
      }
    });
    
    document.querySelectorAll('[data-section^="usuario"]').forEach(l => l.classList.remove('hidden'));
    document.querySelectorAll('[data-section^="empresa"]').forEach(l => l.classList.add('hidden'));
    
    tabs.forEach(t => t.classList.remove('active'));
    document.querySelector('[data-tab="usuario"]').classList.add('active');
  }
  
  // ========================================
  // 🔥 DETECTAR HASH PARA EMPRESAS
  // ========================================
  if (hash === 'empresa-publicar') {
    views.forEach(v => v.classList.add('hidden'));
    
    const publicarView = document.getElementById('empresa-publicar');
    if (publicarView) {
      publicarView.classList.remove('hidden');
    }
    
    sideLinks.forEach(link => {
      link.classList.remove('active');
      if (link.getAttribute('data-section') === 'empresa-publicar') {
        link.classList.add('active');
      }
    });
    
    document.querySelectorAll('[data-section^="empresa"]').forEach(l => l.classList.remove('hidden'));
    document.querySelectorAll('[data-section^="usuario"]').forEach(l => l.classList.add('hidden'));
    
    tabs.forEach(t => t.classList.remove('active'));
    document.querySelector('[data-tab="empresa"]').classList.add('active');
  }
});