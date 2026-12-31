import { createReadStream, createWriteStream } from 'node:fs'
import { pipeline } from 'node:stream/promises'
import { fileURLToPath } from 'node:url'

const inputPath = fileURLToPath(new URL('./stream-input.txt', import.meta.url))
const outputPath = fileURLToPath(new URL('./stream-output.txt', import.meta.url))

try {
  await pipeline(createReadStream(inputPath), createWriteStream(outputPath))
  console.log(`Readable stream copied the example to ${outputPath}`)
} catch (error) {
  console.error('Stream processing failed:', error)
  process.exitCode = 1
}
