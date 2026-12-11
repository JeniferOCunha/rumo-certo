import { spawn, execFileSync } from 'node:child_process';
import { once } from 'node:events';
import { mkdtempSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { runConnector } from './freebase-mysql-connector.mjs';

const database = process.env.FREEBASE_DATABASE;
if (!database || !/^[a-zA-Z0-9_-]+$/.test(database)) {
  throw new Error('Configure FREEBASE_DATABASE com o namespace mostrado no Freebase.');
}
if (!process.env.RUMOCERTO_DB_PASSWORD) {
  throw new Error('Configure RUMOCERTO_DB_PASSWORD com a chave do Freebase.');
}

const tlsDirectory = mkdtempSync(join(tmpdir(), 'rumocerto-mysql-'));
const connector = runConnector(['--tls-dir', tlsDirectory]);
try {
  await once(connector.server, 'listening');

  const trustStore = join(tlsDirectory, 'mysql-trust.p12');
  const storePassword = 'local-truststore';
  execFileSync('keytool', [
    '-importcert', '-noprompt', '-alias', 'freebase-loopback',
    '-file', join(tlsDirectory, 'server-cert.pem'),
    '-keystore', trustStore, '-storetype', 'PKCS12', '-storepass', storePassword,
  ], { stdio: 'inherit' });

  const jdbcOptions = new URLSearchParams({
    sslMode: 'VERIFY_IDENTITY',
    trustCertificateKeyStoreUrl: 'file:' + trustStore,
    trustCertificateKeyStoreType: 'PKCS12',
    trustCertificateKeyStorePassword: storePassword,
    fallbackToSystemTrustStore: 'false',
  });
  const child = spawn('java', ['-jar', '/app/rumocerto.jar'], {
    stdio: 'inherit',
    env: {
      ...process.env,
      SERVER_PORT: process.env.PORT || '8080',
      SPRING_DATASOURCE_URL: `jdbc:mysql://127.0.0.1:13306/${database}?${jdbcOptions}`,
      RUMOCERTO_DB_USER: 'freebase',
      SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE: '3',
      SPRING_DATASOURCE_HIKARI_MINIMUM_IDLE: '0',
    },
  });
  const onTerminate = () => child.kill('SIGTERM');
  process.on('SIGTERM', onTerminate);
  process.on('SIGINT', onTerminate);
  try {
    const [exitCode] = await once(child, 'exit');
    process.exitCode = exitCode ?? 1;
  } finally {
    process.off('SIGTERM', onTerminate);
    process.off('SIGINT', onTerminate);
  }
} finally {
  connector.stop();
}
