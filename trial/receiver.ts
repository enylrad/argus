// The computer side of the trial: answers each message of the phone with its time, and forgets it.
// It listens only inside the computer; the phone arrives with `adb -s <serial> reverse tcp:47811 tcp:47811`.
import { createServer } from 'node:net'

const PORT = 47811
const LENGTH_BYTES = 4
const TIME_BYTES = 8
const HEADER_BYTES = LENGTH_BYTES + TIME_BYTES

createServer(phone => {
  phone.setNoDelay(true)
  let received = Buffer.alloc(0)
  let messages = 0
  let bytes = 0
  phone.on('data', chunk => {
    received = Buffer.concat([received, chunk])
    while (received.length >= HEADER_BYTES) {
      const end = HEADER_BYTES + received.readInt32BE(0)
      if (received.length < end) break
      phone.write(received.subarray(LENGTH_BYTES, HEADER_BYTES))
      received = received.subarray(end)
      messages += 1
      bytes += end
    }
  })
  phone.on('error', error => console.log(error.message))
  phone.on('close', () => console.log(`${messages} messages, ${bytes} bytes`))
}).listen(PORT, '127.0.0.1', () => console.log(`Listening on 127.0.0.1:${PORT}`))
