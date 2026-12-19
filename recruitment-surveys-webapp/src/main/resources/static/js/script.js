// ==============================
// Initial state: clear radios
// ==============================

window.addEventListener('load', function () {
  
  // Clear all radios on load
  document.querySelectorAll('input[type="radio"]').forEach((el) => (el.checked = false));
  
  // Wait for Thymeleaf to finish loading
  setTimeout(() => {
    initializeProgressTracking();
    updateProgress();
  }, 200);
});

// ==============================
// Initialize progress tracking
// ==============================
function initializeProgressTracking() {
  const form = document.querySelector('.survey-form');
  
  if (!form) {
    //console.error('Form .survey-form not found');
    return;
  }
  
  
  // Listen for changes on all inputs
  form.addEventListener('input', function(e) {
    updateProgress();
  });
  
  form.addEventListener('change', function(e) {
    updateProgress();
  });
  
}

// ==============================
// Existing logic: toggle sections based on Yes / No
// ==============================
function enableHTMLSections(HTMLElement, element) {
  
  const htmlElement_yes = document.getElementById("yes" + HTMLElement);
  const htmlElement_no = document.getElementById("no" + HTMLElement);
  if (element.value === "Si") {
    if (htmlElement_yes) {
      htmlElement_yes.style.display = "block";
      htmlElement_yes.classList.remove('hide');
    }
    if (htmlElement_no) {
      htmlElement_no.style.display = "none";
      htmlElement_no.classList.add('hide');
    }
  } else {
    if (htmlElement_yes) {
      htmlElement_yes.style.display = "none";
      htmlElement_yes.classList.add('hide');
    }
    if (htmlElement_no) {
      htmlElement_no.style.display = "block";
      htmlElement_no.classList.remove('hide');
    }
  }

  // Update progress after changing visibility
  setTimeout(updateProgress, 50);
}

// ==============================
// Progress bar
// ==============================
function updateProgress() {
  const progressBar = document.getElementById('progressBar');
  const progressText = document.getElementById('progressText');
  
  if (!progressBar || !progressText) {
    //console.error('Progress elements not found');
    return;
  }
  
  const form = document.querySelector('.survey-form');
  if (!form) {
    //console.error('Form not found in updateProgress');
    return;
  }
  
  // Count fields by type
  let totalFields = 0;
  let completedFields = 0;
  
  // 1. Count visible radio button groups
  const radioGroups = {};
  const radios = form.querySelectorAll('input[type="radio"]');
    
  radios.forEach(radio => {
    if (isElementVisible(radio)) {
      const groupName = radio.name;
      if (!radioGroups[groupName]) {
        radioGroups[groupName] = { checked: false };
      }
      if (radio.checked) {
        radioGroups[groupName].checked = true;
      }
    }
  });
  
  // Count radio groups
  Object.keys(radioGroups).forEach(groupName => {
    totalFields++;
    if (radioGroups[groupName].checked) {
      completedFields++;
    }
  });
  
  
  // 2. Count visible text inputs
  const textInputs = form.querySelectorAll('input[type="text"]');
  
  let visibleTextInputs = 0;
  let completedTextInputs = 0;
  
  textInputs.forEach(input => {
    if (isElementVisible(input)) {
      visibleTextInputs++;
      totalFields++;
      if (input.value && input.value.trim() !== '') {
        completedFields++;
        completedTextInputs++;
      }
    }
  });
    
  // 3. Count visible selects
  const selects = form.querySelectorAll('select');
  selects.forEach(select => {
    if (isElementVisible(select)) {
      totalFields++;
      if (select.value && select.value !== '') {
        completedFields++;
      }
    }
  });
  
  // 4. Count visible textareas
  const textareas = form.querySelectorAll('textarea');
  textareas.forEach(textarea => {
    if (isElementVisible(textarea)) {
      totalFields++;
      if (textarea.value && textarea.value.trim() !== '') {
        completedFields++;
      }
    }
  });
  
  // Calculate percentage
  const percentage = totalFields > 0 ? Math.round((completedFields / totalFields) * 100) : 0;
  
  // Update UI
  progressBar.style.width = percentage + '%';
  progressText.textContent = percentage + '%';
}

// ==============================
// Check whether an element is visible
// ==============================
function isElementVisible(element) {
  if (!element) return false;
  
  let current = element;
  
  // Walk up the DOM
  while (current && current !== document.body) {
    // Check the hide class
    if (current.classList && current.classList.contains('hide')) {
      return false;
    }
    
    // Check the display style
    const style = window.getComputedStyle(current);
    if (style.display === 'none' || style.visibility === 'hidden') {
      return false;
    }
    
    current = current.parentElement;
  }
  
  return true;
}

// ==============================
// Reveal the next section manually
// ==============================
function revealNext(id) {
  const el = document.getElementById(id);
  if (!el) return;
  el.classList.add('visible');
  el.scrollIntoView({behavior: 'smooth', block:'start'});
  updateProgress();
}

// ==============================
// Scroll animation (IntersectionObserver)
// ==============================
document.addEventListener('DOMContentLoaded', () => {
  const io = new IntersectionObserver((entries) => {
    entries.forEach(e => {
      if (e.isIntersecting) {
        e.target.classList.add('visible');
      }
    });
  }, {threshold: 0.2});
  
  document.querySelectorAll('.form-section').forEach(sec => io.observe(sec));
});

// ==============================
// Multi-select chips (optional)
// ==============================
document.addEventListener('click', (e) => {
  const chip = e.target.closest('.chip');
  if (!chip) return;
  chip.classList.toggle('active');
  const cb = chip.querySelector('input[type="checkbox"]');
  if (cb) { 
    cb.checked = !cb.checked;
    updateProgress();
  }
});

document.addEventListener("submit", function (event) {
    const form = event.target;
    const inputs = form.querySelectorAll("input, textarea, select");
    for (let input of inputs) {
        const visible = input.offsetParent !== null;
        if (visible && input.type !== "radio" && input.type !== "checkbox" && input.value.trim() === "") {
            alert("Please fill in all required fields");
            event.preventDefault(); // 🚫 block the submit
            return;
        }
    }
});


