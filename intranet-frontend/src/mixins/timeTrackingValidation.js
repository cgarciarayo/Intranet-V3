export default {
  methods: {
    checkTimeTrackingNotNull(rows, showErrorCallback) {
      let aux = true;
      const timeRegex = /^(?:[01]\d|2[0-4]):[0-5]\d$/;
      rows.forEach((row) => {
        const dias = row.dias[0];
        ["L", "M", "X", "J", "V", "S", "D"].forEach((dia) => {
          const value = dias[dia].hora ? dias[dia].hora.toString().padStart(5, "0") : "00:00";
          if (value !== "" && !timeRegex.test(value)) {
            aux = false;
            if (showErrorCallback) showErrorCallback(dia, value);
          }
        });
      });
      return aux;
    }
  }
};