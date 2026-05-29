import { apiRequest } from "../api";
export async function adminSearchCustomer(accno) {
  return apiRequest(`/admin/search/${accno}`, 'GET');
}
export async function adminUpdateCustomer(accno, userData) {
  return apiRequest(`/admin/update/${accno}`, 'PUT', userData);
}
export async function adminGetCustomers(id){
    return apiRequest(`/admin/customers/${id}`, 'GET');   
}

