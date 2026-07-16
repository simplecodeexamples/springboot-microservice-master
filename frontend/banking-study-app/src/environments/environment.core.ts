export const environment = {
  production: false,
  mode: 'core' as const,
  accountServiceUrl: 'http://localhost:8081',
  transactionServiceUrl: 'http://localhost:8082',
  notificationServiceUrl: 'http://localhost:8083',
  identityServiceUrl: 'http://localhost:8084',
  gatewayUrl: null as string | null,
};
