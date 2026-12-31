import { platform } from 'node:os'
import { createGreeting } from './greeting.js'

console.log(`Built-in os module reports platform: ${platform()}`)
console.log(createGreeting('TalentNext learner'))
