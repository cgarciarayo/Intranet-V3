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
 * Función para cifrar datos de cuenta bancaria
 * @param {Object} accountData - Objeto que contiene los datos de la cuenta.
 * @returns {Object} - Objeto con los datos cifrados, salt y iv
 */
export function encrypt(data) {
  try {
    if (!data) throw new Error("Se requieren datos completos para el cifrado.");

    const salt = CryptoJS.lib.WordArray.random(CONFIG.saltLength);
    const iv = CryptoJS.lib.WordArray.random(CONFIG.ivLength);
    const key = CryptoJS.PBKDF2(CONFIG.passphrase, salt, {
      keySize: CONFIG.keySize / 32,
      iterations: CONFIG.iterationCount
    });

    const dataToEncrypt = {
      account: data,
      salt: salt.toString(CryptoJS.enc.Hex),
      iv: iv.toString(CryptoJS.enc.Hex)
    };

    const jsonData = JSON.stringify(dataToEncrypt);
    const encrypted = CryptoJS.AES.encrypt(jsonData, key, { iv: iv });

    console.log("Encriptar el numero de la cuenta del banco, salt y iv: " + encrypted);

    return encrypted.ciphertext.toString(CryptoJS.enc.Base64);

  } catch (error) {
    console.error("Error al cifrar datos de la cuenta bancaria: ", error);
    throw error;
  }
}

/**
 * Función para descifrar la información de la cuenta bancaria
 * @param {string} encrypted - Datos cifrados en Base64
 * @param {string} salt - Salt en formato Hex
 * @param {string} iv - IV en formato Hex
 * @returns {Object} - Objeto con los datos de la cuenta descifrados
 */
export function decrypt(encrypted, salt, iv) {
  try {
    if (!encrypted || !salt || !iv) throw new Error("Se requieren datos cifrados, salt y iv para descifrar.");

    const key = CryptoJS.PBKDF2(CONFIG.passphrase, CryptoJS.enc.Hex.parse(salt), {
      keySize: CONFIG.keySize / 32,
      iterations: CONFIG.iterationCount
    });

    const cipherParams = CryptoJS.lib.CipherParams.create({
      ciphertext: CryptoJS.enc.Base64.parse(encrypted)
    });

    const decrypted = CryptoJS.AES.decrypt(cipherParams, key, { iv: CryptoJS.enc.Hex.parse(iv) });
    const decryptedText = decrypted.toString(CryptoJS.enc.Utf8);

    const decryptedData = JSON.parse(decryptedText);

    return decryptedData;
  } catch (error) {
    console.error("Error al descifrar datos de la cuenta bancaria: ", error);
    throw error;
  }
}