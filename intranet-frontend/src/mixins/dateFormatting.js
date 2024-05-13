export default {
    methods: {
        //Metodo para los date pickers en los que se selecciona el dia
        setSeparatorToDatePickerDays(date){
            date = date.toString()
            if (date==null || date ==='') return null
            if (date.includes('-'))
                return date.split('-').reverse().join('.')
            else if (date.includes('/'))
                return date.split('/').reverse().join('.')
        },
        //Método para los date pickers en los que se selecciona el mes
        setSeparatorToDatePickerMonths(value){
            if (value==null || value ==='') return null
            let date = new Date(value);
            return (date.getDate() < 10 ? "0" + date.getDate() : date.getDate()) +
                "." +
                (date.getMonth() + 1 < 10
                    ? "0" + (date.getMonth() + 1)
                    : date.getMonth() + 1) +
                "." +
                date.getFullYear();
        }

    },
};