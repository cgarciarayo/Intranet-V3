import CryptoJS from 'crypto-js/crypto-js'

//  Crypto Keys and formats
export const keyStr = 'intranetVue2021'
export const salt = 'ca70e17a698096cfb42047926713dd62'
export const iv = 'a145525c53eafb0258999612b13d9d3e'
export const keySizeFront = 128
export const iterationCountFront = 1000

export function Encrypt (salt, iv, keyStr, keySize, iterationCount, word) {
  var key = CryptoJS.PBKDF2(
    keyStr,
    CryptoJS.enc.Hex.parse(salt),
    { keySize: keySize / 32, iterations: iterationCount })
  var encrypted = CryptoJS.AES.encrypt(
    word,
    key,
    { iv: CryptoJS.enc.Hex.parse(iv) })
  return encrypted.ciphertext.toString(CryptoJS.enc.Base64)
}

export function Decrypt (salt, iv, keyStr, keySize, iterationCount, word) {
  var key = CryptoJS.PBKDF2(
    keyStr,
    CryptoJS.enc.Hex.parse(salt),
    { keySize: keySize / 32, iterations: iterationCount })
  var cipherParams = CryptoJS.lib.CipherParams.create({
    ciphertext: CryptoJS.enc.Base64.parse(word)
  })
  var decrypted = CryptoJS.AES.decrypt(
    cipherParams,
    key,
    { iv: CryptoJS.enc.Hex.parse(iv) })
  var clearData = decrypted.toString(CryptoJS.enc.Utf8)
  return clearData
  }