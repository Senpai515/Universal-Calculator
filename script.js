const JAVA_API = 'http://localhost:8080';
let currentCategory = '';
let debounceTimer;

async function getUnits(category) {
    try {
        const response = await fetch(`${JAVA_API}/units?category=${encodeURIComponent(category)}`);
        if (!response.ok) throw new Error("Network error fetching units");
        return await response.json();
    } catch (e) {
        console.error("Failed to fetch units:", e);
        return [];
    }
}

async function convertValue(category, value, fromUnit, toUnit) {
    const response = await fetch(`${JAVA_API}/convert?category=${encodeURIComponent(category)}&value=${encodeURIComponent(value)}&fromUnit=${encodeURIComponent(fromUnit)}&toUnit=${encodeURIComponent(toUnit)}`);
    if (!response.ok) throw new Error("Conversion failed on backend");
    return await response.json();
}

function showPage(targetId) {
    const pages = document.querySelectorAll('.page-section');
    pages.forEach(page => page.style.display = 'none');
    document.getElementById(targetId).style.display = 'flex';
}

async function setupConverter(category, label) {
    currentCategory = category;
    document.getElementById('converter-title').textContent = `${label} Converter`;
    
    const units = await getUnits(category);
    const fromSelect = document.getElementById('from-unit');
    const toSelect = document.getElementById('to-unit');
    
    fromSelect.innerHTML = '';
    toSelect.innerHTML = '';
    
    units.forEach(unit => {
        fromSelect.add(new Option(unit, unit));
        toSelect.add(new Option(unit, unit));
    });

    if (units.length > 1) {
        toSelect.selectedIndex = 1;
    }
    
    document.getElementById('input-value').value = '1';
    await performConversion();
}

async function performConversion() {
    const value = document.getElementById('input-value').value;
    const fromUnit = document.getElementById('from-unit').value;
    const toUnit = document.getElementById('to-unit').value;

    if (!value || isNaN(value)) {
        document.getElementById('result-display').textContent = '';
        document.getElementById('formula-note').textContent = '';
        return;
    }
    
    if (!fromUnit || !toUnit) return;

    try {
        const data = await convertValue(currentCategory, value, fromUnit, toUnit);
        if (data.result === undefined) return;

        const resultStr = Number(data.result).toPrecision(6);
        
        const resultDisplay = document.getElementById('result-display');
        resultDisplay.textContent = resultStr;
        
        resultDisplay.classList.remove('result-pop');
        void resultDisplay.offsetWidth; // Trigger reflow for seamless animation restart
        resultDisplay.classList.add('result-pop');

        document.getElementById('formula-note').textContent = data.formula;

        saveToHistory({
            category: currentCategory,
            fromValue: value,
            fromUnit: fromUnit,
            toValue: resultStr,
            toUnit: toUnit,
            timestamp: new Date().toLocaleString()
        });
    } catch (e) {
        console.error("Conversion failed:", e);
    }
}

function saveToHistory(entry) {
    let history = JSON.parse(localStorage.getItem('uniconvert-history')) || [];
    
    // Prevent duplicate sequential entries in history from typing
    if (history.length > 0 && 
        history[0].fromValue === entry.fromValue && 
        history[0].fromUnit === entry.fromUnit &&
        history[0].toUnit === entry.toUnit) {
        return;
    }

    history.unshift(entry);
    if (history.length > 20) history.pop();
    localStorage.setItem('uniconvert-history', JSON.stringify(history));
}

function renderHistory() {
    const historyList = document.getElementById('history-list');
    historyList.innerHTML = '';
    const history = JSON.parse(localStorage.getItem('uniconvert-history')) || [];
    history.forEach(item => {
        const li = document.createElement('li');
        li.innerHTML = `<strong>${item.category}</strong>: ${item.fromValue} ${item.fromUnit} = ${item.toValue} ${item.toUnit} <br><small>${item.timestamp}</small>`;
        historyList.appendChild(li);
    });
}

function clearHistory() {
    localStorage.removeItem('uniconvert-history');
    renderHistory();
}

document.addEventListener('DOMContentLoaded', () => {
    const savedTheme = localStorage.getItem('uniconvert-theme');
    if (savedTheme === 'light') document.documentElement.classList.add('light-mode');

    document.getElementById('mode-toggle').addEventListener('click', () => {
        document.documentElement.classList.toggle('dark-mode');
        document.documentElement.classList.toggle('light-mode');
        localStorage.setItem('uniconvert-theme', document.documentElement.classList.contains('light-mode') ? 'light' : 'dark');
    });

    document.querySelectorAll('.category-card').forEach(card => {
        card.addEventListener('click', () => {
            setupConverter(card.dataset.category, card.querySelector('p').textContent);
            showPage('converter-page');
        });
    });

    document.getElementById('input-value').addEventListener('input', () => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(performConversion, 400); // 400ms debounce
    });
    document.getElementById('from-unit').addEventListener('change', performConversion);
    document.getElementById('to-unit').addEventListener('change', performConversion);

    document.getElementById('swap-btn').addEventListener('click', () => {
        const fromSelect = document.getElementById('from-unit');
        const toSelect = document.getElementById('to-unit');
        const temp = fromSelect.selectedIndex;
        fromSelect.selectedIndex = toSelect.selectedIndex;
        toSelect.selectedIndex = temp;
        performConversion();
    });

    document.getElementById('copy-btn').addEventListener('click', () => {
        const result = document.getElementById('result-display').textContent;
        if (result && result !== 'Error' && result !== 'Backend Error') {
            navigator.clipboard.writeText(result);
            const originalText = document.getElementById('copy-btn').textContent;
            document.getElementById('copy-btn').textContent = 'Copied!';
            setTimeout(() => document.getElementById('copy-btn').textContent = originalText, 1500);
        }
    });

    document.getElementById('clear-history-btn').addEventListener('click', clearHistory);

    document.getElementById('category-search').addEventListener('input', (e) => {
        const term = e.target.value.toLowerCase();
        document.querySelectorAll('.category-card').forEach(card => {
            const label = card.querySelector('p').textContent.toLowerCase();
            card.style.display = label.includes(term) ? 'block' : 'none';
        });
    });

    document.getElementById('nav-home').addEventListener('click', () => showPage('home-page'));
    document.getElementById('back-btn').addEventListener('click', () => showPage('home-page'));
    document.getElementById('nav-history').addEventListener('click', () => {
        renderHistory();
        showPage('history-page');
    });
    
    showPage('home-page');
});
