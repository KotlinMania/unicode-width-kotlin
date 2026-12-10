// Mocha's 2 s default times out heavy browser test suites; match the 120 s Node test timeout.
config.client = config.client || {};
config.client.mocha = Object.assign({}, config.client.mocha, { timeout: 120000 });

// Full Unicode corpus checks can keep the browser busy between Socket.IO heartbeats.
// Allow 120 s for a pong and browser activity; test deadlines stay at 120 s.
config.pingTimeout = 120000;
config.browserNoActivityTimeout = 120000;
