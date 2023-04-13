export default {
    methods: {
        numberToString(num) {
            num += ''
            let numberToString = num.split('.')
            let entero = numberToString[0]
            let decimal = numberToString.length > 1 
                ? ',' + numberToString[1] 
                : ''
            let regex = /(\d+)(\d{3})/
            while (regex.test(entero)) {
                entero = entero.replace(regex, '$1' + '.' + '$2')
            }
            return entero + decimal
        },
        stringToNumber(str) {
            if (typeof str === 'string') {
                if (str !== '') {
                let toNumberStr = str.split(',')
                let entero = toNumberStr[0]
                let decimal = toNumberStr.length > 1
                    ? '.' + toNumberStr[1]
                    : ''
                entero = entero.replace(/[$.]/g,'')
                if (decimal !== '') return parseFloat(entero + decimal).toFixed(2)
                else return parseInt(entero)
                }
                else return ''
            }
            else return str
        }
    }
}