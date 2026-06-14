import requests

def test(port):
    base_url = f"http://127.0.0.1:{port}"
    print(f"  [TEST] Testing status-service core-concepts-and-metrics on port {port}")
    
    # 1. GET /api/status
    res = requests.get(f"{base_url}/api/status", timeout=10)
    if res.status_code != 200:
        return False, f"GET /api/status failed: status={res.status_code}"
    data = res.json()
    if data.get("status") != "ok" or not data.get("servedBy"):
        return False, f"GET /api/status response invalid: {data}"
        
    # 2. GET /api/heavy
    res = requests.get(f"{base_url}/api/heavy?load=1000", timeout=10)
    if res.status_code != 200:
        return False, f"GET /api/heavy failed: status={res.status_code}"
    data = res.json()
    if data.get("result") != "completed":
        return False, f"GET /api/heavy response invalid: {data}"
        
    # 3. GET /api/metrics
    res = requests.get(f"{base_url}/api/metrics", timeout=10)
    if res.status_code != 200:
        return False, f"GET /api/metrics failed: status={res.status_code}"
    data = res.json()
    if "requestCount" not in data or "servedBy" not in data:
        return False, f"GET /api/metrics response invalid: {data}"
        
    return True, "Core concepts and metrics endpoints verified successfully."
