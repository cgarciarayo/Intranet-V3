import CryptoJS from 'crypto-js'

const CONFIG = {
  passphrase: process.env.VUE_APP_PASSPHRASE || 'intranetV32024',
  keySize: 128,
  iterationCount: 1000,
  saltLength: 16,
  ivLength: 16, 
  mode: CryptoJS.mode.CBC,
  padding: CryptoJS.pad.Pkcs7
};

export function encrypt(data) {
  try {
    if (!data) throw new Error("Se requieren datos completos para el cifrado.");

    const salt = CryptoJS.lib.WordArray.random(CONFIG.saltLength);
    const iv = CryptoJS.lib.WordArray.random(CONFIG.ivLength);
    const key = CryptoJS.PBKDF2(CONFIG.passphrase, salt, {
      keySize: CONFIG.keySize / 32,
      iterations: CONFIG.iterationCount
    });

    const accountData = JSON.stringify({ account: data });
    console.log(accountData);

    const encryptedAccount = CryptoJS.AES.encrypt(accountData, key, { iv: iv }).toString();

    const encryptedData = {
      encryptedAccount,
      salt: CryptoJS.enc.Base64.stringify(salt),
      iv: CryptoJS.enc.Base64.stringify(iv)
    };

    const encryptedDataString = JSON.stringify(encryptedData);
    const finalEncryptedPackage = CryptoJS.enc.Base64.stringify(CryptoJS.enc.Utf8.parse(encryptedDataString));

    console.log("Datos cifrados y empaquetados: ", finalEncryptedPackage);

    return finalEncryptedPackage;

  } catch (error) {
    console.error("Error al cifrar datos: ", error);
    throw error;
  }
}

export function decrypt(encryptedPackage) {
  try {
    if (!encryptedPackage || typeof encryptedPackage !== 'string') {
      console.error("El paquete cifrado no es una cadena, es de tipo:", typeof encryptedPackage);
      throw new Error("El paquete cifrado no es una cadena.");
    }

    console.log("Paquete cifrado recibido:", encryptedPackage);

    const encryptedDataString = CryptoJS.enc.Base64.parse(encryptedPackage).toString(CryptoJS.enc.Utf8);
    console.log("Cadena de datos cifrados decodificada:", encryptedDataString);

    const parsedPackage = JSON.parse(encryptedDataString);
    console.log("Paquete parseado:", parsedPackage);

    const salt = CryptoJS.enc.Base64.parse(parsedPackage.salt);
    const iv = CryptoJS.enc.Base64.parse(parsedPackage.iv);
    const key = CryptoJS.PBKDF2(CONFIG.passphrase, salt, {
      keySize: CONFIG.keySize / 32,
      iterations: CONFIG.iterationCount
    });

    console.log("Clave generada para el descifrado:", key.toString());

    const decrypted = CryptoJS.AES.decrypt(parsedPackage.encryptedAccount, key, { iv: iv });
    console.log("Datos descifrados en bruto:", decrypted);

    const decryptedText = decrypted.toString(CryptoJS.enc.Utf8);
    console.log("Texto descifrado:", decryptedText);

    const decryptedData = JSON.parse(decryptedText);
    console.log("Datos descifrados y parseados:", decryptedData);

    return decryptedData.account;
  } catch (error) {
    console.error("Error al descifrar datos: ", error);
    throw error;
  }
}

export function encryptLogin(username, password) {
  try {
      console.log("Starting encryption...");
      
      const salt = CryptoJS.lib.WordArray.random(CONFIG.saltLength);
      console.log("Generated salt:", salt.toString());

      const iv = CryptoJS.lib.WordArray.random(CONFIG.ivLength);
      console.log("Generated iv:", iv.toString());

      const key = CryptoJS.PBKDF2(CONFIG.passphrase, salt, {
          keySize: CONFIG.keySize / 32,
          iterations: CONFIG.iterationCount
      });
      console.log("Generated key:", key.toString());

      const encryptedUsername = CryptoJS.AES.encrypt(username, key, {
          iv: iv,
          mode: CONFIG.mode,
          padding: CONFIG.padding
      }).toString();
      console.log("Encrypted username:", encryptedUsername);

      const encryptedPassword = CryptoJS.AES.encrypt(password, key, {
          iv: iv,
          mode: CONFIG.mode,
          padding: CONFIG.padding
      }).toString();
      console.log("Encrypted password:", encryptedPassword);

      return { 
          encryptedUsername, 
          encryptedPassword,
          salt: CryptoJS.enc.Base64.stringify(salt),
          iv: CryptoJS.enc.Base64.stringify(iv)
      };
  } catch (error) {
      console.error("Encryption failed:", error);
      throw new Error('Encryption failed');
  }
}