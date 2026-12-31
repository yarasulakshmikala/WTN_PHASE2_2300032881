const messageBuffer = Buffer.from('Node.js buffers hold bytes of data.', 'utf8')

console.log('Buffer text:', messageBuffer.toString('utf8'))
console.log('Buffer bytes:', messageBuffer)
console.log('Byte length:', messageBuffer.length)
console.log('Hex representation:', messageBuffer.toString('hex'))
