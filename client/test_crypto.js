const crypto = require('crypto');

async function testCryptoFlow() {
  console.log("Generating ECDSA P-256 Key Pair...");
  const { publicKey, privateKey } = crypto.generateKeyPairSync('ec', {
      namedCurve: 'prime256v1'
  });
  
  // This matches the format WebCrypto exports as 'spki'
  const pubKeyBase64 = publicKey.export({ type: 'spki', format: 'der' }).toString('base64');
  console.log("Public Key Base64:", pubKeyBase64.substring(0, 30) + "...");
  
  const username = "testuser_" + Date.now();
  console.log(`Registering user [${username}]...`);
  
  const res1 = await fetch("http://localhost:8080/api/auth/register", {
     method: "POST", headers: {"Content-Type": "application/json"},
     body: JSON.stringify({username: username, publicKey: pubKeyBase64})
  });
  console.log("Register Response:", res1.status, await res1.text());
  
  console.log(`Fetching challenge for [${username}]...`);
  const res2 = await fetch("http://localhost:8080/api/auth/challenge/" + username);
  const data = await res2.json();
  const challenge = data.challenge;
  console.log("Received Challenge:", challenge);
  
  console.log("Signing challenge using IEEE P1363 (WebCrypto compatible) formatting...");
  const signatureP1363 = crypto.sign(null, Buffer.from(challenge), {
      key: privateKey,
      dsaEncoding: 'ieee-p1363'
  });
  const sigBase64 = signatureP1363.toString('base64');
  console.log("Signature Base64:", sigBase64.substring(0, 30) + "...");
  
  console.log("Logging in with signature...");
  const res3 = await fetch("http://localhost:8080/api/auth/login", {
      method: "POST", headers: {"Content-Type": "application/json"},
      body: JSON.stringify({username: username, signature: sigBase64})
  });
  console.log("Login Response Status:", res3.status);
  const loginBody = await res3.text();
  console.log("Login Response Body:", loginBody);
  
  if (res3.status === 200) {
      console.log("🎉 SUCCESS: Login validated the ECDSA signature correctly!");
  } else {
      console.error("❌ FAILED: Still returning " + res3.status);
  }
}

testCryptoFlow();
