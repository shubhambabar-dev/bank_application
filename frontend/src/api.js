  // Client-side API interactions
  const BASE_URL = import.meta.env?.VITE_API_BASE_URL || 'http://localhost:8081/api/bank';

  export async function apiRequest(path, method = 'GET', body) {
    const options = {
      method,
      headers: {
        'Content-Type': 'application/json',
      },
    };

    if (body) {
      options.body = JSON.stringify(body);
    }

    const response = await fetch(`${BASE_URL}${path}`, options);
    
    let data;
    const contentType = response.headers.get('content-type');
    if (contentType && contentType.includes('application/json')) {
      data = await response.json();
    } else {
      data = await response.text();
    }

    if (!response.ok) {
      const errorMsg = typeof data === 'object' ? (data.message || data.error || 'Something went wrong') : data;
      throw new Error(errorMsg || 'Something went wrong');
    }

    return data;
  }