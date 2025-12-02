package com.dunkler.cablecalct;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BaseDatos extends SQLiteOpenHelper {
    public static final String DBNAME = "Calculos.db";
    private static final int DBVERSION = 1;

    // Constante de la tabla
    public static final String TABLENAME = "ResultadosCable";
    public static final String Col_ID = "ID";
    public static final String Col_Nombre = "Nombre";
    public static final String Col_Altura = "AlturaTotal";
    public static final String Col_Angulo = "AnguloOjos";
    public static final String Col_Distancia = "Distancia";

    // Consulta sql para crear la tabla

    public static final String CREATE_TABLE_RESULTADOS = "CREATE TABLE " + TABLENAME +
            "("
            + Col_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + Col_Nombre + " TEXT NOT NULL, "
            + Col_Altura + " TEXT NOT NULL, "
            + Col_Angulo + " TEXT NOT NULL, "
            + Col_Distancia + " TEXT NOT NULL);";

    public BaseDatos(Context context) {
        super(context, DBNAME, null, DBVERSION);
    }
    // Crea la tabla
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_RESULTADOS);
    }
    // Actualiza la tabla
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLENAME);
        onCreate(db);
    }
    // Inserta un nuevo registro
    public boolean insertData(String nombre, String altura, String angulo, String distancia) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        // Asignamos los Valore a las columnas
        contentValues.put(Col_Nombre, nombre);
        contentValues.put(Col_Altura, altura);
        contentValues.put(Col_Angulo, angulo);
        contentValues.put(Col_Distancia, distancia);

        // Insertamos los valores en la tabla
        long result = db.insert(TABLENAME, null, contentValues);
        db.close();

        // Si el resultado es -1, significa que no se pudo insertar
        return result != -1;


    }

    public Cursor getHistorial() {
        SQLiteDatabase db = this.getReadableDatabase();

        // Consulta sql para obtener todos los registros de la tabla
        Cursor res = db.rawQuery(
                "SELECT " + Col_ID + ", " + Col_Nombre + ", " + Col_Altura + ", " + Col_Angulo + ", " + Col_Distancia +
                        " FROM " + TABLENAME, null
        );

        // Nota: No cerramos la DB aquí, ya que el Cursor necesita estar abierto para ser usado en la Activity.
        // El Cursor debe cerrarse en la Activity.
        return res;
    }
    public  Integer deleteData(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLENAME, "ID = ?", new String[]{id});
    }

    // Función para obtener los datos de UN solo registro por su ID
    public Cursor getItemById(String id) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Buscamos la fila donde el ID coincida
        Cursor res = db.rawQuery("SELECT * FROM " + TABLENAME + " WHERE ID = ?", new String[]{id});
        return res;
    }

}
