const API_BASE_URL = 'http://localhost:8080/api/intersections';
let isSystemPaused = false;
let updateInterval;

class TrafficSignalManager {
    constructor() {
        this.init();
    }

    async init() {
        this.setupEventListeners();
        await this.loadIntersections();
        this.startAutoUpdate();
    }

    setupEventListeners() {
        // Add Intersection Button
        document.getElementById('addIntersection').addEventListener('click', () => {
            this.showAddModal();
        });

        // Pause System Button
        document.getElementById('pauseSystem').addEventListener('click', () => {
            this.togglePauseSystem();
        });

        // Reset All Button
        document.getElementById('resetAll').addEventListener('click', () => {
            this.resetAllSignals();
        });

        // Modal Close Button
        document.querySelector('.close').addEventListener('click', () => {
            this.hideAddModal();
        });

        // Form Submit
        document.getElementById('intersectionForm').addEventListener('submit', (e) => {
            e.preventDefault();
            this.addIntersection();
        });

        // Close modal when clicking outside
        window.addEventListener('click', (e) => {
            const modal = document.getElementById('addModal');
            if (e.target === modal) {
                this.hideAddModal();
            }
        });
    }

    showAddModal() {
        document.getElementById('addModal').style.display = 'block';
    }

    hideAddModal() {
        document.getElementById('addModal').style.display = 'none';
        document.getElementById('intersectionForm').reset();
    }

    async loadIntersections() {
        try {
            const response = await fetch(API_BASE_URL, {
                method: 'GET',
                headers: {
                    'Accept': 'application/json',
                    'Content-Type': 'application/json'
                }
            });
            
            if (!response.ok) {
                console.error(`HTTP error! status: ${response.status}`);
                return;
            }
            
            const intersections = await response.json();
            this.renderIntersections(intersections);
        } catch (error) {
            console.error('Error loading intersections:', error);
        }
    }

    renderIntersections(intersections) {
        const container = document.getElementById('intersectionsList');
        container.innerHTML = '';

        if (!intersections || intersections.length === 0) {
            container.innerHTML = '<div class="no-data">No intersections found. Add your first intersection!</div>';
            return;
        }

        intersections.forEach(intersection => {
            const card = this.createIntersectionCard(intersection);
            container.appendChild(card);
        });
    }

    createIntersectionCard(intersection) {
        const card = document.createElement('div');
        card.className = 'intersection-card';
        card.dataset.id = intersection.id;

        // Determine current state color
        let timerColor = '#2c3e50';
        let timerText = '';
        
        if (intersection.currentState === 'RED') {
            timerColor = '#e74c3c';
            timerText = 'RED';
        } else if (intersection.currentState === 'YELLOW') {
            timerColor = '#f39c12';
            timerText = 'YELLOW';
        } else if (intersection.currentState === 'GREEN') {
            timerColor = '#27ae60';
            timerText = 'GREEN';
        }

        card.innerHTML = `
            <div class="intersection-header">
                <div class="intersection-name">${intersection.name}</div>
                <div class="timer" style="color: ${timerColor}">
                    ${intersection.remainingTime}s
                </div>
            </div>
            
            <div class="signal-indicator">
                <div class="light red ${intersection.currentState === 'RED' ? 'active' : ''}"></div>
                <div class="light yellow ${intersection.currentState === 'YELLOW' ? 'active' : ''}"></div>
                <div class="light green ${intersection.currentState === 'GREEN' ? 'active' : ''}"></div>
            </div>
            
            <div class="current-state" style="color: ${timerColor}; font-weight: bold; text-align: center; margin: 10px 0;">
                Current: ${timerText}
            </div>
            
            <div class="signal-controls">
                <div class="control-column">
                    <h3>Force Red</h3>
                    <div class="duration-item">
                        <span class="duration-label">Red:</span>
                        <span class="duration-value">${intersection.redDuration}s</span>
                    </div>
                    <div class="duration-item">
                        <span class="duration-label">Yellow:</span>
                        <span class="duration-value">${intersection.yellowDuration}s</span>
                    </div>
                    <div class="duration-item">
                        <span class="duration-label">Green:</span>
                        <span class="duration-value">${intersection.greenDuration}s</span>
                    </div>
                    <div class="force-buttons">
                        <button class="btn btn-force-red" onclick="trafficManager.forceRed(${intersection.id})">
                            <i class="fas fa-hand-paper"></i> Force Red
                        </button>
                    </div>
                </div>
                
                <div class="control-column">
                    <h3>Force Green</h3>
                    <div class="duration-item">
                        <span class="duration-label">Red:</span>
                        <span class="duration-value">${intersection.redDuration}s</span>
                    </div>
                    <div class="duration-item">
                        <span class="duration-label">Yellow:</span>
                        <span class="duration-value">${intersection.yellowDuration}s</span>
                    </div>
                    <div class="duration-item">
                        <span class="duration-label">Green:</span>
                        <span class="duration-value">${intersection.greenDuration}s</span>
                    </div>
                    <div class="force-buttons">
                        <button class="btn btn-force-green" onclick="trafficManager.forceGreen(${intersection.id})">
                            <i class="fas fa-walking"></i> Force Green
                        </button>
                    </div>
                </div>
            </div>
            
            <div class="action-buttons">
                <button class="btn btn-reset" onclick="trafficManager.resetSignal(${intersection.id})" style="margin-right: 10px; background: #3498db;">
                    <i class="fas fa-redo"></i> Reset
                </button>
                <button class="btn remove-btn" onclick="trafficManager.removeIntersection(${intersection.id})">
                    <i class="fas fa-trash"></i> Remove
                </button>
            </div>
        `;

        return card;
    }

    async addIntersection() {
        const name = document.getElementById('intersectionName').value;
        const redDuration = parseInt(document.getElementById('redDuration').value);
        const yellowDuration = parseInt(document.getElementById('yellowDuration').value);
        const greenDuration = parseInt(document.getElementById('greenDuration').value);

        if (!name || isNaN(redDuration) || isNaN(yellowDuration) || isNaN(greenDuration)) {
            alert('Please fill all fields with valid values');
            return;
        }

        const intersection = {
            name: name,
            redDuration: redDuration,
            yellowDuration: yellowDuration,
            greenDuration: greenDuration,
            currentState: 'RED',
            remainingTime: redDuration
        };

        try {
            const response = await fetch(API_BASE_URL, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                },
                body: JSON.stringify(intersection)
            });

            if (response.ok) {
                this.hideAddModal();
                await this.loadIntersections();
                alert('Intersection added successfully!');
            } else {
                const error = await response.json();
                alert(`Error: ${error.message || 'Failed to add intersection'}`);
            }
        } catch (error) {
            console.error('Error adding intersection:', error);
            alert('Failed to connect to server. Make sure backend is running on port 8080.');
        }
    }

    async forceRed(intersectionId) {
        try {
            const response = await fetch(`${API_BASE_URL}/${intersectionId}/force-red`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                }
            });
            
            if (response.ok) {
                await this.loadIntersections();
            }
        } catch (error) {
            console.error('Error forcing red:', error);
        }
    }

    async forceGreen(intersectionId) {
        try {
            const response = await fetch(`${API_BASE_URL}/${intersectionId}/force-green`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                }
            });
            
            if (response.ok) {
                await this.loadIntersections();
            }
        } catch (error) {
            console.error('Error forcing green:', error);
        }
    }

    async resetSignal(intersectionId) {
        try {
            const response = await fetch(`${API_BASE_URL}/${intersectionId}/reset`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                }
            });
            
            if (response.ok) {
                await this.loadIntersections();
            }
        } catch (error) {
            console.error('Error resetting signal:', error);
        }
    }

    async removeIntersection(intersectionId) {
        if (!confirm('Are you sure you want to remove this intersection?')) return;

        try {
            const response = await fetch(`${API_BASE_URL}/${intersectionId}`, {
                method: 'DELETE',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                }
            });
            
            if (response.ok) {
                await this.loadIntersections();
            }
        } catch (error) {
            console.error('Error removing intersection:', error);
        }
    }

    async togglePauseSystem() {
        try {
            const response = await fetch(`${API_BASE_URL}/pause`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                }
            });
            
            if (response.ok) {
                isSystemPaused = !isSystemPaused;
                
                const pauseBtn = document.getElementById('pauseSystem');
                pauseBtn.innerHTML = isSystemPaused ? 
                    '<i class="fas fa-play"></i> Resume System' : 
                    '<i class="fas fa-pause"></i> Pause System';
                    
                pauseBtn.className = isSystemPaused ? 
                    'btn btn-success' : 'btn btn-warning';
            }
        } catch (error) {
            console.error('Error toggling pause:', error);
        }
    }

    async resetAllSignals() {
        if (!confirm('Are you sure you want to reset all signals?')) return;

        try {
            const response = await fetch(`${API_BASE_URL}/reset-all`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                }
            });
            
            if (response.ok) {
                await this.loadIntersections();
            }
        } catch (error) {
            console.error('Error resetting all signals:', error);
        }
    }

    startAutoUpdate() {
        // Update every second
        updateInterval = setInterval(async () => {
            if (!isSystemPaused) {
                await this.loadIntersections();
            }
        }, 1000);
    }
}

// Initialize the application
document.addEventListener('DOMContentLoaded', () => {
    window.trafficManager = new TrafficSignalManager();
});