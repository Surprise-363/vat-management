import service from './request'

export const authApi = {
  login: (data: any) => service.post('/auth/login', data),
  me: () => service.get('/auth/me'),
  logout: () => service.post('/auth/logout'),
  changePassword: (data: any) => service.put('/auth/password', data)
}

export const userApi = {
  page: (params: any) => service.get('/system/users', { params }),
  options: () => service.get('/system/users/options'),
  create: (data: any) => service.post('/system/users', data),
  update: (id: number, data: any) => service.put(`/system/users/${id}`, data),
  remove: (id: number) => service.delete(`/system/users/${id}`),
  resetPassword: (id: number, password: string) => service.put(`/system/users/${id}/password`, { password })
}

export const roleApi = {
  list: () => service.get('/system/roles'),
  perms: () => service.get('/system/roles/perms'),
  create: (data: any) => service.post('/system/roles', data),
  update: (id: number, data: any) => service.put(`/system/roles/${id}`, data),
  remove: (id: number) => service.delete(`/system/roles/${id}`)
}

export const configApi = {
  rates: () => service.get('/config/rates'),
  codes: () => service.get('/config/codes'),
  orgs: () => service.get('/config/orgs'),
  saveRate: (id: number | null, data: any) => id ? service.put(`/config/rates/${id}`, data) : service.post('/config/rates', data),
  saveCode: (id: number | null, data: any) => id ? service.put(`/config/codes/${id}`, data) : service.post('/config/codes', data),
  saveOrg: (id: number | null, data: any) => id ? service.put(`/config/orgs/${id}`, data) : service.post('/config/orgs', data)
}

export const outputApi = {
  policies: (params: any) => service.get('/output/policies', { params }),
  createPolicy: (data: any) => service.post('/output/policies', data),
  issueInvoice: (id: number) => service.post(`/output/policies/${id}/invoice`),
  invoices: (params: any) => service.get('/output/invoices', { params }),
  redInvoice: (id: number, reason: string) => service.post(`/output/invoices/${id}/red`, { reason })
}

export const inputApi = {
  invoices: (params: any) => service.get('/input/invoices', { params }),
  createInvoice: (data: any) => service.post('/input/invoices', data),
  verify: (id: number) => service.post(`/input/invoices/${id}/verify`),
  certify: (id: number) => service.post(`/input/invoices/${id}/certify`),
  transfers: (params: any) => service.get('/input/transfers', { params }),
  manualTransfer: (data: any) => service.post('/input/transfers/manual', data)
}

export const integrationApi = {
  feeControl: (data: any) => service.post('/integration/fee-control/transfers', data, {
    headers: { 'X-Integration-Key': 'vat-demo-key' }
  }),
  payment: (data: any) => service.post('/integration/payment/transfers', data, {
    headers: { 'X-Integration-Key': 'vat-demo-key' }
  })
}

export const filingApi = {
  returns: (params: any) => service.get('/filing/returns', { params }),
  generate: (taxPeriod: string, orgId = 1) => service.post('/filing/returns/generate', { taxPeriod, orgId }),
  submit: (id: number) => service.post(`/filing/returns/${id}/submit`),
  pay: (id: number) => service.post(`/filing/returns/${id}/pay`),
  detail: (id: number) => service.get(`/filing/returns/${id}`),
  recon: (taxPeriod: string) => service.get('/filing/recon', { params: { taxPeriod } })
}

export const taxBureauApi = {
  status: () => service.get('/tax-bureau/status'),
  logs: (params: any) => service.get('/tax-bureau/logs', { params })
}

export const dashboardApi = {
  overview: (taxPeriod?: string) => service.get('/dashboard/overview', { params: { taxPeriod } })
}