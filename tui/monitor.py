import asyncio
import time
import psutil
import redis
import psycopg2
import requests
from textual.app import App, ComposeResult
from textual.containers import Grid, Vertical
from textual.widgets import Header, Footer, Static
from textual.reactive import reactive

class MetricWidget(Static):
    # Reactive value; updates the widget when changed
    value = reactive("Loading...")

    def render(self):
        return f"[b]{self.name}[/b]\n\n{self.value}"

class MonitorDashboard(App):
    CSS = """
    Grid {
        grid-size: 3 3;
        grid-gutter: 1 2;
        padding: 1;
    }
    MetricWidget {
        background: $panel;
        color: $text;
        border: solid $accent;
        padding: 1;
        content-align: center middle;
    }
    """
    
    BINDINGS = [("q", "quit", "Quit Dashboard")]

    def compose(self) -> ComposeResult:
        yield Header(show_clock=True)
        
        # Define widgets
        self.w_cpu = MetricWidget(name="CPU Usage")
        self.w_ram = MetricWidget(name="RAM Usage")
        self.w_db_lat = MetricWidget(name="DB Latency")
        self.w_redis_mem = MetricWidget(name="Redis Mem")
        self.w_ws_conn = MetricWidget(name="Active WS")
        self.w_users = MetricWidget(name="Active Users")
        self.w_throughput = MetricWidget(name="Msg / Sec")
        self.w_health = MetricWidget(name="System Health")

        with Grid():
            yield self.w_cpu
            yield self.w_ram
            yield self.w_health
            yield self.w_db_lat
            yield self.w_redis_mem
            yield self.w_throughput
            yield self.w_ws_conn
            yield self.w_users
            
        yield Footer()

    def on_mount(self):
        self.set_interval(1.0, self.update_metrics)
        self.redis_client = redis.Redis(host='localhost', port=6379, db=0)

    async def update_metrics(self):
        # 1. System Metrics
        cpu = psutil.cpu_percent()
        ram = psutil.virtual_memory().percent
        self.w_cpu.value = f"[green]{cpu}%[/green]" if cpu < 80 else f"[red]{cpu}%[/red]"
        self.w_ram.value = f"[green]{ram}%[/green]" if ram < 80 else f"[red]{ram}%[/red]"

        # 2. Redis Metrics
        try:
            info = self.redis_client.info()
            used_mem = info.get('used_memory_human', 'N/A')
            self.w_redis_mem.value = f"[cyan]{used_mem}[/cyan]"
        except Exception:
            self.w_redis_mem.value = "[red]Disconnected[/red]"

        # 3. DB Latency
        try:
            t0 = time.time()
            conn = psycopg2.connect("dbname=securemessaging user=user password=password host=localhost")
            conn.close()
            lat = (time.time() - t0) * 1000
            self.w_db_lat.value = f"[cyan]{lat:.1f} ms[/cyan]"
        except Exception:
            self.w_db_lat.value = "[red]Disconnected[/red]"

        # 4. Spring Boot Actuator
        try:
            resp = requests.get("http://localhost:8080/actuator/health", timeout=1)
            self.w_health.value = f"[green]UP[/green]" if resp.json().get('status') == 'UP' else "[red]DOWN[/red]"
            
            # Additional metric endpoints would populate WS / Users / Throughput
            # Currently mocked until custom actuator endpoints are wired
            self.w_ws_conn.value = "0"
            self.w_users.value = "0"
            self.w_throughput.value = "0"
        except Exception:
            self.w_health.value = "[red]Offline[/red]"
            self.w_ws_conn.value = "-"
            self.w_users.value = "-"
            self.w_throughput.value = "-"

if __name__ == "__main__":
    app = MonitorDashboard()
    app.run()
