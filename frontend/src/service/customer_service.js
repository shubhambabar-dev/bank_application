import { apiRequest } from "../api";

export async function getAccount(accno) {
  return apiRequest(`/customer/account/${accno}/id`, 'GET');
}
export async function depositFunds(accno, amount) {
  return apiRequest('/customer/deposit', 'POST', { accno, amount });
}
export async function withdrawFunds(accno, amount) {
  return apiRequest('/customer/withdraw', 'POST', { accno, amount });
}
export async function getTransactions(accno) {
  return apiRequest(`/customer/transactions/${accno}`, 'GET');
}
export async function checkBalance(accno) {
  return apiRequest(`/customer/balance/${accno}`, 'GET');
}