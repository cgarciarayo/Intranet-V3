import CryptoJS from 'crypto-js';

// Configuraciones para el cifrado
const CONFIG = {
  passphrase: 'intranetV32024',
  keySize: 128,
  iterationCount: 1000,
  saltLength: 128 / 8,
  ivLength: 128 / 8
};

/**
 * Función para cifrar datos
 * @param {string} data - Datos a cifrar
 * @returns {Object} - Objeto con los datos cifrados, salt y iv
 */
export function encrypt(data) {
  try {
    if (!data) throw new Error("Se requieren datos para el cifrado.");

    const salt = CryptoJS.lib.WordArray.random(CONFIG.saltLength);
    const iv = CryptoJS.lib.WordArray.random(CONFIG.ivLength);
    const key = CryptoJS.PBKDF2(CONFIG.passphrase, salt, {
      keySize: CONFIG.keySize / 32,
      iterations: CONFIG.iterationCount
    });

    const encrypted = CryptoJS.AES.encrypt(data, key, { iv: iv });

    return {
      encrypted: encrypted.ciphertext.toString(CryptoJS.enc.Base64),
      salt: salt.toString(CryptoJS.enc.Hex),
      iv: iv.toString(CryptoJS.enc.Hex)
    };
  } catch (error) {
    console.error("Error al cifrar datos: ", error);
    throw error;
  }
}

/**
 * Función para descifrar datos
 * @param {string} data - Datos cifrados en Base64
 * @param {string} salt - Salt en formato Hex
 * @param {string} iv - IV en formato Hex
 * @returns {string} - Datos descifrados
 */
export function decrypt(data, salt, iv) {
  try {
    if (!data || !salt || !iv) throw new Error("Se requieren datos, salt y iv para descifrar.");

    const key = CryptoJS.PBKDF2(CONFIG.passphrase, CryptoJS.enc.Hex.parse(salt), {
      keySize: CONFIG.keySize / 32,
      iterations: CONFIG.iterationCount
    });

    const cipherParams = CryptoJS.lib.CipherParams.create({
      ciphertext: CryptoJS.enc.Base64.parse(data)
    });

    const decrypted = CryptoJS.AES.decrypt(cipherParams, key, { iv: CryptoJS.enc.Hex.parse(iv) });

    return decrypted.toString(CryptoJS.enc.Utf8);
  } catch (error) {
    console.error("Error al cifrar datos: ", error);
    throw error;
  }
}