import { readFileSync } from 'node:fs'
import { readFile, writeFile } from 'node:fs/promises'
import { fileURLToPath } from 'node:url'

const inputPath = fileURLToPath(new URL('./stream-input.txt', import.meta.url))
const outputPath = fileURLToPath(new URL('./filesystem-output.txt', import.meta.url))

try {
  const synchronousText = readFileSync(inputPath, 'utf8')
  console.log('Synchronous read:', synchronousText.split(/\r?\n/)[0])

  const asynchronousText = await readFile(inputPath, 'utf8')
  await writeFile(outputPath, `${asynchronousText}\nWritten asynchronously by filesystem.js.\n`)
  console.log(`Asynchronously read input and wrote ${outputPath}`)
} catch (error) {
  console.error('File system example failed:', error)
  process.exitCode = 1
}
